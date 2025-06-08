package com.labpro;

import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CourierTest {

    @Test
    void testCourierCreationAndGetters() {
        // Arrange: nilai-nilai valid sesuai spesifikasi
        String name      = "Budi Santoso";
        Gender gender    = Gender.MALE;
        String phoneNumber = "08123456789";
        LocalDate dob    = LocalDate.of(1990, 1, 1);
        String photoPath = "/path/to/photo.jpg";

        // Act: buat instance Courier
        Courier courier = new Courier(name, gender, phoneNumber, photoPath, dob);

        // Assert: objek tidak null dan semua getter mengembalikan nilai yang sesuai
        assertNotNull(courier, "Courier seharusnya berhasil dibuat");
        assertEquals(name,      courier.getName(),      "Nama courier harus sesuai");
        assertEquals(gender,    courier.getGender(),    "Gender courier harus sesuai");
        assertEquals(dob,       courier.getBirthDate(), "Tanggal lahir courier harus sesuai");
        assertEquals(photoPath, courier.getPhotoPath(), "Path foto harus sesuai");
        assertEquals(phoneNumber, courier.getPhoneNumber(), "Nomor telepon harus sesuai");
        assertFalse(courier.isDeleted(), "Courier baru harusnya tidak dihapus");
    }

    @Test
    void testCourierCreationWithFullConstructor() {
        // Arrange
        int id = 1;
        String name = "Siti Nurhaliza";
        Gender gender = Gender.FEMALE;
        String phoneNumber = "08987654321";
        String photoPath = "/path/to/photo2.jpg";
        LocalDate birthDate = LocalDate.of(1985, 5, 15);
        boolean isDeleted = true;

        // Act
        Courier courier = new Courier(id, name, gender, phoneNumber, photoPath, birthDate, isDeleted);

        // Assert
        assertEquals(id, courier.getId(), "ID harus sesuai");
        assertEquals(name, courier.getName(), "Nama harus sesuai");
        assertEquals(gender, courier.getGender(), "Gender harus sesuai");
        assertEquals(phoneNumber, courier.getPhoneNumber(), "Nomor telepon harus sesuai");
        assertEquals(photoPath, courier.getPhotoPath(), "Path foto harus sesuai");
        assertEquals(birthDate, courier.getBirthDate(), "Tanggal lahir harus sesuai");
        assertTrue(courier.isDeleted(), "Status deleted harus sesuai");
    }

    @Test
    void testNameValidation() {
        // Test nama terlalu pendek
        assertThrows(IllegalArgumentException.class, () -> {
            new Courier("AB", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nama kurang dari 3 karakter harus melempar exception");

        // Test nama kosong
        assertThrows(IllegalArgumentException.class, () -> {
            new Courier("", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nama kosong harus melempar exception");

        // Test nama valid 3 karakter
        assertDoesNotThrow(() -> {
            new Courier("ABC", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nama 3 karakter harus valid");
    }

    @Test
    void testPhoneNumberValidation() {
        // Test nomor telepon terlalu pendek
        assertThrows(IllegalArgumentException.class, () -> {
            new Courier("Valid Name", Gender.MALE, "123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nomor telepon kurang dari 10 digit harus melempar exception");

        // Test nomor telepon terlalu panjang
        assertThrows(IllegalArgumentException.class, () -> {
            new Courier("Valid Name", Gender.MALE, "1234567890123456", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nomor telepon lebih dari 15 digit harus melempar exception");

        // Test nomor telepon dengan karakter non-digit
        assertThrows(IllegalArgumentException.class, () -> {
            new Courier("Valid Name", Gender.MALE, "081234567a9", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nomor telepon dengan karakter non-digit harus melempar exception");

        // Test nomor telepon valid 10 digit
        assertDoesNotThrow(() -> {
            new Courier("Valid Name", Gender.MALE, "0812345678", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nomor telepon 10 digit harus valid");

        // Test nomor telepon valid 15 digit
        assertDoesNotThrow(() -> {
            new Courier("Valid Name", Gender.MALE, "081234567890123", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Nomor telepon 15 digit harus valid");
    }

    @Test
    void testGenderValidation() {
        // Test gender null
        assertThrows(IllegalArgumentException.class, () -> {
            new Courier("Valid Name", null, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Gender null harus melempar exception");

        // Test semua nilai gender yang valid
        assertDoesNotThrow(() -> {
            new Courier("Valid Name", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Gender MALE harus valid");

        assertDoesNotThrow(() -> {
            new Courier("Valid Name", Gender.FEMALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Gender FEMALE harus valid");

        assertDoesNotThrow(() -> {
            new Courier("Valid Name", Gender.OTHER, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Gender OTHER harus valid");
    }

    @Test
    void testBirthDateValidation() {
        // Test birth date null
        assertThrows(IllegalArgumentException.class, () -> {
            new Courier("Valid Name", Gender.MALE, "08123456789", "/path/photo.jpg", null);
        }, "Birth date null harus melempar exception");

        // Test birth date valid
        assertDoesNotThrow(() -> {
            new Courier("Valid Name", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        }, "Birth date valid harus tidak melempar exception");
    }

    @Test
    void testSetters() {
        // Arrange
        Courier courier = new Courier("Valid Name", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));

        // Test setName
        courier.setName("New Name");
        assertEquals("New Name", courier.getName(), "Nama harus ter-update");

        // Test setGender
        courier.setGender(Gender.FEMALE);
        assertEquals(Gender.FEMALE, courier.getGender(), "Gender harus ter-update");

        // Test setPhoneNumber
        courier.setPhoneNumber("08987654321");
        assertEquals("08987654321", courier.getPhoneNumber(), "Nomor telepon harus ter-update");

        // Test setPhotoPath
        courier.setPhotoPath("/new/path/photo.jpg");
        assertEquals("/new/path/photo.jpg", courier.getPhotoPath(), "Path foto harus ter-update");

        // Test setBirthDate
        LocalDate newDate = LocalDate.of(1985, 5, 15);
        courier.setBirthDate(newDate);
        assertEquals(newDate, courier.getBirthDate(), "Tanggal lahir harus ter-update");

        // Test setDeleted
        courier.setDeleted(true);
        assertTrue(courier.isDeleted(), "Status deleted harus ter-update");
    }

    @Test
    void testSetterValidations() {
        Courier courier = new Courier("Valid Name", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));

        // Test setName dengan nama invalid
        assertThrows(IllegalArgumentException.class, () -> {
            courier.setName("AB");
        }, "setName dengan nama pendek harus melempar exception");

        // Test setGender dengan null
        assertThrows(IllegalArgumentException.class, () -> {
            courier.setGender(null);
        }, "setGender dengan null harus melempar exception");

        // Test setPhoneNumber dengan nomor invalid
        assertThrows(IllegalArgumentException.class, () -> {
            courier.setPhoneNumber("123");
        }, "setPhoneNumber dengan nomor pendek harus melempar exception");

        // Test setBirthDate dengan null
        assertThrows(IllegalArgumentException.class, () -> {
            courier.setBirthDate(null);
        }, "setBirthDate dengan null harus melempar exception");
    }

    @Test
    void testSoftDeleteAndRestore() {
        // Arrange
        Courier courier = new Courier("Valid Name", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));

        // Assert initial state
        assertFalse(courier.isDeleted(), "Courier baru harus tidak dihapus");

        // Test soft delete
        courier.softDelete();
        assertTrue(courier.isDeleted(), "Courier harus terhapus setelah softDelete()");

        // Test restore
        courier.restore();
        assertFalse(courier.isDeleted(), "Courier harus ter-restore setelah restore()");
    }

    @Test
    void testIdGeneration() {
        // Reset counter untuk test yang konsisten
        new Courier("Test", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1)).resetCounter();
        
        // Create multiple couriers dan cek ID increment
        Courier courier1 = new Courier("Courier 1", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        Courier courier2 = new Courier("Courier 2", Gender.FEMALE, "08987654321", "/path/photo.jpg", LocalDate.of(1985, 5, 15));
        
        assertTrue(courier2.getId() > courier1.getId(), "ID kedua courier harus lebih besar dari yang pertama");
        assertEquals(courier1.getId() + 1, courier2.getId(), "ID harus increment sebesar 1");
    }

    @Test
    void testResetCounter() {
        // Create courier untuk increment counter
        Courier courier1 = new Courier("Courier 1", Gender.MALE, "08123456789", "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        int idBeforeReset = courier1.getId();
        
        // Reset counter
        courier1.resetCounter();
        
        // Create courier baru setelah reset
        Courier courier2 = new Courier("Courier 2", Gender.FEMALE, "08987654321", "/path/photo.jpg", LocalDate.of(1985, 5, 15));
        
        assertEquals(1, courier2.getId(), "ID setelah reset counter harus mulai dari 1");
    }

    @Test
    void testPhotoPathCanBeNull() {
        // Test bahwa photoPath boleh null
        assertDoesNotThrow(() -> {
            Courier courier = new Courier("Valid Name", Gender.MALE, "08123456789", null, LocalDate.of(1990, 1, 1));
            assertNull(courier.getPhotoPath(), "Photo path harus bisa null");
        }, "Photo path null harus diperbolehkan");
    }

    @Test
    void testAllGenderValues() {
        // Test semua enum Gender
        LocalDate dob = LocalDate.of(1990, 1, 1);
        
        Courier maleCourier = new Courier("Male Courier", Gender.MALE, "08123456789", "/path/photo.jpg", dob);
        assertEquals(Gender.MALE, maleCourier.getGender());
        
        Courier femaleCourier = new Courier("Female Courier", Gender.FEMALE, "08987654321", "/path/photo.jpg", dob);
        assertEquals(Gender.FEMALE, femaleCourier.getGender());
        
        Courier otherCourier = new Courier("Other Courier", Gender.OTHER, "08555666777", "/path/photo.jpg", dob);
        assertEquals(Gender.OTHER, otherCourier.getGender());
    }
}
