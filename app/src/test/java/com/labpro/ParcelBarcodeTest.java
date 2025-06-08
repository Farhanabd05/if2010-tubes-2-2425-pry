// package com.labpro;
// import com.labpro.Logistic.Parcel;
// import com.labpro.util.ParcelService;
// import com.labpro.util.BarcodeGenerator;
// import org.junit.jupiter.api.AfterEach;
// import org.junit.jupiter.api.Test;

// import java.io.File;

// import static org.junit.jupiter.api.Assertions.*;

// class ParcelBarcodeTest {

//     private final String barcodeDir = System.getProperty("user.dir") + File.separator + "barcodes";

//     @AfterEach
//     void cleanUp() {
//         File dir = new File(barcodeDir);
//         if (dir.exists()) {
//             for (File f : dir.listFiles()) {
//                 f.delete();
//             }
//             dir.delete();
//         }
//     }

//     @Test
//     void testBarcodeGeneratedOnConstructor() {
//         // Buat Parcel baru
//         Parcel p = new Parcel(100, 50, 30, 200, "electronics");

//         // Path harus ter-set
//         String path = p.getBarcodePath();
//         assertNotNull(path, "barcodePath tidak boleh null setelah konstruksi");

//         // File PNG harus ada
//         File barcodeFile = new File(path);
//         assertTrue(barcodeFile.exists(), "File barcode harus dibuat di " + path);

//         // Nama file sesuai <id>.png
//         assertTrue(path.endsWith(p.getId() + ".png"),
//                    "Nama file barcode harus: <parcelId>.png");
//     }
// }
