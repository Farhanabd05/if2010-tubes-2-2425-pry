package com.labpro.BarcodeScanner;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.EnumMap;
import java.util.Map;

public class StaticBarcodeTest {
	public static void main(String[] args) throws Exception {
		// 1) load the image
		BufferedImage img = ImageIO.read(
				new File("D:/ABANG/ITB/Semester 4/OOP/tubes2/if2010-tubes-2-2425-pry/app/src/main/resources/barcode.jpg"));


		// 2) configure ZXing the same way you do in your scanner
		Map<DecodeHintType,Object> hints = new EnumMap<>(DecodeHintType.class);
		hints.put(DecodeHintType.POSSIBLE_FORMATS, java.util.List.of(
				BarcodeFormat.CODE_128,
				BarcodeFormat.EAN_13
		));
		hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);

		MultiFormatReader reader = new MultiFormatReader();
		reader.setHints(hints);

		// 3) attempt decode
		LuminanceSource source = new BufferedImageLuminanceSource(img);
		BinaryBitmap bitmap   = new BinaryBitmap(new HybridBinarizer(source));
		try {
			Result result = reader.decodeWithState(bitmap);
			System.out.println("Decoded text: " + result.getText());
		} catch (NotFoundException e) {
			System.err.println("No barcode found in static image");
		}
	}
}
