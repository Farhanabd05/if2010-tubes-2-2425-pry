package com.labpro.BarcodeScanner;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.GlobalHistogramBinarizer;

public class BarcodeScannerService {

	private final Webcam webcam;
	private ScheduledExecutorService executor;  // Remove final to allow recreation
	private final MultiFormatReader reader;
	private final Consumer<String> onBarcodeScanned;
	private volatile boolean scanning = false;
	private volatile boolean snapshotWritten = false;
	private JFrame frame;

	public BarcodeScannerService(Consumer<String> onBarcodeScanned) {
		this.onBarcodeScanned = onBarcodeScanned;

		// Configure ZXing reader hints
		Map<DecodeHintType,Object> hints = new EnumMap<>(DecodeHintType.class);
		List<BarcodeFormat> formats = Arrays.asList(BarcodeFormat.EAN_13, BarcodeFormat.CODE_128);
		hints.put(DecodeHintType.POSSIBLE_FORMATS, formats);
		hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);

		reader = new MultiFormatReader();
		reader.setHints(hints);

		// Initialize webcam with VGA resolution
		webcam = Webcam.getDefault();
		Dimension[] supported = webcam.getViewSizes();
		Dimension vga = WebcamResolution.VGA.getSize();
		Dimension chosen = Arrays.asList(supported).contains(vga) ? vga : supported[0];
		System.out.printf("Camera modes: %s → using %dx%d%n",
				Arrays.toString(supported), chosen.width, chosen.height);
		webcam.setViewSize(chosen);
	}

	public void start() {
		if (scanning) {
			if (frame != null) {
				SwingUtilities.invokeLater(() -> frame.setVisible(true));
			}
			return;
		}

		scanning = true;
		executor = Executors.newSingleThreadScheduledExecutor();  // Create new executor

		// Create and show window if needed
		SwingUtilities.invokeLater(() -> {
			try {
				if (!webcam.isOpen()) {
					webcam.open();
				}

				if (frame == null) {
					frame = new JFrame("Barcode Scanner");
					frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);  // Just hide the window
					frame.add(new WebcamPanel(webcam));
					frame.pack();
					
					// Add window listener
					frame.addWindowListener(new java.awt.event.WindowAdapter() {
						@Override
						public void windowClosing(java.awt.event.WindowEvent windowEvent) {
							stop();
						}
					});
				}
				frame.setVisible(true);
			} catch (Exception e) {
				System.err.println("Error starting webcam: " + e.getMessage());
				stop();
			}
		});

		// Start scanning loop
		executor.scheduleAtFixedRate(() -> {
			if (!scanning || !webcam.isOpen()) return;

			try {
				BufferedImage capture = webcam.getImage();
				if (capture == null) {
					System.err.println("No frame grabbed");
					return;
				}

				// Scan the frame
				LuminanceSource source = new BufferedImageLuminanceSource(capture);
				BinaryBitmap bitmap = new BinaryBitmap(new GlobalHistogramBinarizer(source));

				Result result = reader.decodeWithState(bitmap);
				if (result != null) {
					String code = result.getText();
					System.out.println("[SCAN] Detected: " + code);
					onBarcodeScanned.accept(code);
				}
			} catch (NotFoundException e) {
				// no barcode in this frame — ignore
			} catch (Exception e) {
				System.err.println("Decoding error: " + e);
			}
		}, 0, 500, TimeUnit.MILLISECONDS);
	}

	public void stop() {
		scanning = false;
		
		// Hide window
		if (frame != null) {
			SwingUtilities.invokeLater(() -> frame.setVisible(false));
		}

		// Shutdown executor
		if (executor != null) {
			executor.shutdown();
			try {
				if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
					executor.shutdownNow();
				}
			} catch (InterruptedException e) {
				executor.shutdownNow();
			}
		}
	}

	public boolean isScanning() {
		return frame != null && frame.isVisible();
	}

	protected void finalize() throws Throwable {
		try {
			if (webcam != null && webcam.isOpen()) {
				webcam.close();
			}
			if (executor != null) {
				executor.shutdownNow();
			}
		} finally {
			super.finalize();
		}
	}
}
