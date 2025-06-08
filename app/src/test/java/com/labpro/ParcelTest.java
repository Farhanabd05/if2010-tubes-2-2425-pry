package com.labpro;

import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.enums.ParcelStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParcelTest {

    @Test
    void testParcelCreationAndGetters() {
        // Arrange: nilai-nilai valid sesuai spesifikasi
        int id = 1; // ID harus unik, bisa diatur sesuai kebutuhan
        ParcelStatus status = ParcelStatus.REGISTERED;
        double length = 10.0;
        double width  = 5.0;
        double height = 2.0;
        double weight = 500.0;
        String itemType = "Elektronik";

        // Act: buat instance Parcel
        Parcel parcel = new Parcel(id, length, width, height, weight, itemType, status, null);

        // Assert: objek tidak null dan semua getter sesuai
        assertNotNull(parcel, "Parcel seharusnya berhasil dibuat");
        assertEquals(id,          parcel.getId(),       "ID parcel harus sesuai");
        assertEquals(status,      parcel.getParcelStatus(),   "Status parcel harus sesuai");
        assertEquals(length,      parcel.getLength(),   "Panjang parcel harus sesuai");
        assertEquals(width,       parcel.getWidth(),    "Lebar parcel harus sesuai");
        assertEquals(height,      parcel.getHeight(),   "Tinggi parcel harus sesuai");
        assertEquals(weight,      parcel.getWeight(),   "Berat parcel harus sesuai");
        assertEquals(itemType,    parcel.getItemType(), "Jenis barang harus sesuai");
    }
        @Test
    void testZeroLengthThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(0.0,  10.0, 10.0, 100.0, "Elektronik"),
            "Panjang = 0 harus melempar IllegalArgumentException");
    }

    @Test
    void testNegativeWidthThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(10.0, -5.0, 10.0, 100.0, "Elektronik"),
            "Lebar negatif harus melempar IllegalArgumentException");
    }

    @Test
    void testZeroHeightThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(10.0, 10.0, 0.0, 100.0, "Elektronik"),
            "Tinggi = 0 harus melempar IllegalArgumentException");
    }

    @Test
    void testNegativeWeightThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(10.0, 10.0, 10.0, -50.0, "Elektronik"),
            "Berat negatif harus melempar IllegalArgumentException");
    }

    @Test
    void testEmptyItemTypeThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(10.0, 10.0, 10.0, 100.0, ""),
            "Jenis barang kosong harus melempar IllegalArgumentException");
    }

    @Test
    void testNullItemTypeThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(10.0, 10.0, 10.0, 100.0, null),
            "Jenis barang null harus melempar IllegalArgumentException");
    }

    // --- Konstruktor dengan ID dan Status eksplisit ---
    @Test
    void testZeroIdThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(0, 10.0, 10.0, 10.0, 100.0, "Elektronik", ParcelStatus.UNREGISTERED, null),
            "ID = 0 harus melempar IllegalArgumentException");
    }

    @Test
    void testNegativeIdThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(-1, 10.0, 10.0, 10.0, 100.0, "Elektronik", ParcelStatus.UNREGISTERED, null),
            "ID negatif harus melempar IllegalArgumentException");
    }

    @Test
    void testNullStatusThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Parcel(1, 10.0, 10.0, 10.0, 100.0, "Elektronik", null, null),
            "Status null harus melempar IllegalArgumentException");
    }

    @Test
    void testBarcodePathAttribute() {
        Parcel p = new Parcel(
            1,
            10, 5, 2,
            500,
            "Elektronik",
            ParcelStatus.REGISTERED, null
        );
        assertNull(p.getBarcodePath(), "Awalnya barcodePath harus null");

        String path = "/barcodes/P001.png";
        p.setBarcodePath(path);
        assertEquals(path, p.getBarcodePath(), "Getter harus mengembalikan path yang diset");
    }

}
