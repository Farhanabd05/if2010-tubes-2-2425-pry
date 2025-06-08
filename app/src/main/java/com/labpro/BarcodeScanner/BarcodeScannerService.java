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
	private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
	private final MultiFormatReader reader;
	private final Consumer<String> onBarcodeScanned;
	private volatile boolean scanning = false;
	private volatile boolean snapshotWritten = false;

	public BarcodeScannerService(Consumer<String> onBarcodeScanned) {
		this.onBarcodeScanned = onBarcodeScanned;

		// 1) configure ZXing reader hints
		Map<DecodeHintType,Object> hints = new EnumMap<>(DecodeHintType.class);
		List<BarcodeFormat> formats = Arrays.asList(BarcodeFormat.EAN_13, BarcodeFormat.CODE_128);
		hints.put(DecodeHintType.POSSIBLE_FORMATS, formats);
		hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);

		reader = new MultiFormatReader();
		reader.setHints(hints);

		// 2) pick a supported resolution (prefer VGA)
		webcam = Webcam.getDefault();
		Dimension[] supported = webcam.getViewSizes();
		Dimension vga       = WebcamResolution.VGA.getSize();
		Dimension chosen    = Arrays.asList(supported).contains(vga) ? vga : supported[0];
		System.out.printf("Camera modes: %s → using %dx%d%n",
				Arrays.toString(supported), chosen.width, chosen.height);
		webcam.setViewSize(chosen);
	}

	public void start() {
		if (scanning) return;
		scanning = true;

		// Open & show webcam panel on EDT
		SwingUtilities.invokeLater(() -> {
			webcam.open();
			JFrame frame = new JFrame("Barcode Scanner");
			frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
			frame.add(new WebcamPanel(webcam));
			frame.pack();
			frame.setVisible(true);
		});

		// Schedule the scan loop
		executor.scheduleAtFixedRate(() -> {
			if (!scanning || !webcam.isOpen()) return;

			BufferedImage capture = webcam.getImage();
			if (capture == null) {
				System.err.println("No frame grabbed");
				return;
			}

			// Dump one snapshot to disk for your inspection
			if (!snapshotWritten) {
				try {
					ImageIO.write(capture, "PNG", new File("camera-snapshot.png"));
					System.out.println("Wrote camera-snapshot.png for debug");
				} catch (Exception e) {
					System.err.println("Snapshot write failed: " + e);
				}
				snapshotWritten = true;
			}

			try {
				// Always scan the full frame
				LuminanceSource source = new BufferedImageLuminanceSource(capture);
				BinaryBitmap bitmap    = new BinaryBitmap(new GlobalHistogramBinarizer(source));

				Result result = reader.decodeWithState(bitmap);
				if (result != null) {
					String code = result.getText();
					System.out.println("[SCAN] Detected: " + code);
					onBarcodeScanned.accept(code);
					// leave scanning running so you can rescan if needed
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
		executor.shutdownNow();
		if (webcam.isOpen()) {
			webcam.close();
		}
	}

	public boolean isScanning() {
		return scanning;
	}
}
