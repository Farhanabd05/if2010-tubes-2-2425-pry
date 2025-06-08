package com.labpro.BarcodeScanner;

import com.labpro.BarcodeScanner.BarcodeScannerService;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.enums.ParcelStatus;

import java.util.*;
import java.util.stream.Collectors;

public class ScannerApp {

	//
	// 1) Define your itemType ↔ code mappings here:
	//
	private static final Map<String, Integer> ITEM_TYPE_CODE = Map.of(
			"electronics",  7,
			"clothing",    12,
			"toys",        25,
			"books",       31
			// …add as many as you need…
	);

	// reverse lookup for decoding
	private static final Map<Integer, String> CODE_ITEM_TYPE =
			ITEM_TYPE_CODE.entrySet()
					.stream()
					.collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

	public static void main(String[] args) {
		// 2) Print some dummy parcels and their barcode payloads:
		List<Parcel> dummyParcels = List.of(
				new Parcel(100,  50,  30,  200, "electronics"),  // 100×50×30 mm, 200 g
				new Parcel(150,  75,  40,  500, "clothing"),     // 150×75×40 mm, 500 g
				new Parcel(200, 100,  60, 1000, "toys"),         // 200×100×60 mm,1000 g
				new Parcel( 80, 120,  20,  150, "books")         // 80×120×20 mm, 150 g
		);

		System.out.println("=== Dummy Parcels & Their 19-Digit Codes ===");
		for (Parcel p : dummyParcels) {
			int code = ITEM_TYPE_CODE.get(p.getItemType());
			String payload = String.format(
					"%04d%04d%04d%05d%02d",
					(int)p.getLength(),
					(int)p.getWidth(),
					(int)p.getHeight(),
					(int)p.getWeight(),
					code
			);
			System.out.printf("%s → %s%n", p, payload);
		}
		System.out.println();

		// 3) Start live scanning
		System.out.println("Opening camera for barcode scanning...");
		BarcodeScannerService scanner = new BarcodeScannerService(barcodeText -> {
			System.out.println("Raw scanned text: " + barcodeText);

			// 4) Parse back into fields:
			int length   = Integer.parseInt(barcodeText.substring(0,  4));
			int width    = Integer.parseInt(barcodeText.substring(4,  8));
			int height   = Integer.parseInt(barcodeText.substring(8, 12));
			int weight   = Integer.parseInt(barcodeText.substring(12,17));
			int typeCode = Integer.parseInt(barcodeText.substring(17,19));

			String itemType = CODE_ITEM_TYPE.getOrDefault(typeCode, "unknown");

			Parcel p = new Parcel(length, width, height, weight, itemType);
			System.out.println("Decoded Parcel → " + p);
		});

		scanner.start();

		// ensure camera closes on exit
		Runtime.getRuntime().addShutdownHook(new Thread(scanner::stop));
	}
}
