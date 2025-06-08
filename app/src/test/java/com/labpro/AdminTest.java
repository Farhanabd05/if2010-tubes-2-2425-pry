package com.labpro;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.InternationalShipment;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;

class AdminTest {
    
    private Admin admin;
    
    @BeforeEach
    void setUp() {
        admin = Admin.getInstance();
        // Clear all data before each test
        admin.clearAllCouriers();
        admin.clearAllParcels();
        admin.clearAllShipments();
    }
    
    @Test
    @DisplayName("Test Singleton pattern untuk Admin")
    void testSingleton() {
        Admin a1 = Admin.getInstance();
        Admin a2 = Admin.getInstance();
        assertSame(a1, a2, "Admin.getInstance() harus mengembalikan instance yang sama");
    }
    
    @Test
    @DisplayName("Test CRUD operasi untuk Courier")
    void testCourierCRUD() {
        // Buat Courier
        Courier c1 = new Courier("KurirA", Gender.MALE, "081234567890", null, LocalDate.of(1990,1,1));
        Courier c2 = new Courier("KurirB", Gender.FEMALE, "081234567891", null, LocalDate.of(1995,5,5));

        // addCourier
        admin.addCourier(c1);
        admin.addCourier(c2);
        assertTrue(admin.containsCourier(c1.getId()), "Courier c1 harus ada setelah addCourier");
        assertTrue(admin.containsCourier(c2.getId()), "Courier c2 harus ada setelah addCourier");

        // getCourier
        Courier fetched = admin.getCourier(c1.getId());
        assertNotNull(fetched, "getCourier harus mengembalikan objek Courier");
        assertEquals("KurirA", fetched.getName(), "getCourier harus mengembalikan objek Courier yang benar");

        // updateCourier (ubah nama dan telepon)
        c1.setName("KurirA2");
        c1.setPhoneNumber("081234567892");
        admin.updateCourier(c1);
        Courier updated = admin.getCourier(c1.getId());
        assertEquals("KurirA2", updated.getName(), "Nama Courier harus ter-update");
        assertEquals("081234567892", updated.getPhoneNumber(), "Phone number Courier harus ter-update");

        // removeCourier
        admin.removeCourier(c2.getId());
        assertFalse(admin.containsCourier(c2.getId()), "Courier c2 harus terhapus setelah removeCourier");

        // clearAllCouriers
        admin.clearAllCouriers();
        assertTrue(admin.getAllCouriers().isEmpty(), "Semua courier harus terhapus setelah clearAllCouriers");
    }
    
    @Test
    @DisplayName("Test CRUD operasi untuk Parcel")
    void testParcelCRUD() {
        // Buat Parcel
        Parcel p1 = new Parcel(10, 20, 30, 500, "Elektronik");
        Parcel p2 = new Parcel(15, 25, 35, 1000, "Pakaian");

        // addParcel
        admin.addParcel(p1);
        admin.addParcel(p2);
        assertTrue(admin.containsParcel(p1.getId()), "Parcel p1 harus ada setelah addParcel");
        assertTrue(admin.containsParcel(p2.getId()), "Parcel p2 harus ada setelah addParcel");

        // getParcel
        Parcel fetched = admin.getParcel(p2.getId());
        assertNotNull(fetched, "getParcel harus mengembalikan objek Parcel");
        assertEquals("Pakaian", fetched.getItemType(), "getParcel harus mengembalikan objek Parcel yang benar");

        // updateParcel (ubah berat dan jenis barang)
        p1.setWeight(750);
        p1.setItemType("Gadget");
        admin.updateParcel(p1);
        Parcel updated = admin.getParcel(p1.getId());
        assertEquals(750.0, updated.getWeight(), "Weight Parcel harus ter-update");
        assertEquals("Gadget", updated.getItemType(), "ItemType Parcel harus ter-update");

        // removeParcel
        admin.removeParcel(p2.getId());
        assertFalse(admin.containsParcel(p2.getId()), "Parcel p2 harus terhapus setelah removeParcel");

        // clearAllParcels
        admin.clearAllParcels();
        assertTrue(admin.getAllParcels().isEmpty(), "Semua parcel harus terhapus setelah clearAllParcels");
    }
    
    @Test
    @DisplayName("Test CRUD operasi untuk Shipment")
    void testShipmentCRUD() {
        // Buat objek Shipment
        DomesticShipment ds = new DomesticShipment(
                "Jakarta", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Alice", "081234567890", "Bob", "081234567891",
                new ArrayList<>(), new ArrayList<>()
        );
        InternationalShipment is = new InternationalShipment(
                "London", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Charlie", "081234567892", "Diana", "081234567893",
                new ArrayList<>(), new ArrayList<>(),
                "TAX001", "/path/to/doc.pdf"
        );

        // addShipment
        admin.addShipment(ds);
        admin.addShipment(is);
        assertTrue(admin.containsShipment(ds.getId()), "DomesticShipment ds harus ada setelah addShipment");
        assertTrue(admin.containsShipment(is.getId()), "InternationalShipment is harus ada setelah addShipment");

        // getShipment
        Shipment fetched = admin.getShipment(is.getId());
        assertNotNull(fetched, "getShipment harus mengembalikan objek Shipment");
        assertEquals("London", fetched.getDestination(), "getShipment harus mengembalikan objek Shipment yang benar");

        // Test metode di dalam Shipment
        Parcel parcel = new Parcel(100, 50, 20, 200, "Barang");
        ds.addParcel(parcel);
        ds.setShipmentStatus(ShipmentStatus.DIPROSES);
        assertEquals(ParcelStatus.REGISTERED, parcel.getParcelStatus(), "Parcel status harus REGISTERED setelah addParcel ke shipment");
        
        ds.updateShipmentToMenungguKurir();
        assertEquals(ShipmentStatus.MENUNGGU_KURIR, ds.getShipmentStatus(), "Shipment status harus MENUNGGU_KURIR setelah updateShipmentToMenungguKurir");

        // Set courier
        Courier c = new Courier("KurirC", Gender.MALE, "081234567894", null, LocalDate.now());
        ds.setCourier(c);
        assertEquals(ShipmentStatus.DIKIRIM, ds.getShipmentStatus(), "Shipment status harus DIKIRIM setelah setCourier()");
        
        ds.markAsDelivered();
        assertEquals(ShipmentStatus.TIBA_DI_TUJUAN, ds.getShipmentStatus(), "Shipment status harus TIBA_DI_TUJUAN setelah markAsDelivered()");

        // Test cancelShipment
        Parcel parcel2 = new Parcel(5, 5, 5, 50, "Dokumen");
        is.addParcel(parcel2);
        is.setShipmentStatus(ShipmentStatus.DIPROSES);
        is.updateShipmentToMenungguKurir();
        is.setCourier(c);
        assertEquals(ShipmentStatus.DIKIRIM, is.getShipmentStatus(), "Shipment status International harus DIKIRIM setelah setCourier()");
        
        is.cancelShipment();
        assertEquals(ShipmentStatus.GAGAL, is.getShipmentStatus(), "Shipment status harus GAGAL setelah cancelShipment()");

        // removeShipment
        admin.removeShipment(ds.getId());
        assertFalse(admin.containsShipment(ds.getId()), "Shipment ds harus terhapus setelah removeShipment");
        assertEquals(ParcelStatus.UNREGISTERED, parcel.getParcelStatus(), "Parcel harus UNREGISTERED setelah removeShipment menghapus shipment");

        // clearAllShipments
        admin.clearAllShipments();
        assertTrue(admin.getAllShipments().getAll().isEmpty(), "Semua shipment harus terhapus setelah clearAllShipments");
    }
    
    @Test
    @DisplayName("Test soft delete Courier dan login")
    void testSoftDeleteCourierAndLogin() {
        Courier c1 = new Courier("KurirX", Gender.FEMALE, "081234567895", null, LocalDate.now());
        admin.addCourier(c1);

        // Buat Shipment yang menggunakan c1
        DomesticShipment ds = new DomesticShipment(
                "Bandung", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Eve", "081234567896", "Frank", "081234567897",
                new ArrayList<>(), new ArrayList<>()
        );
        ds.addParcel(new Parcel(10, 10, 10, 500, "Barang"));
        ds.setShipmentStatus(ShipmentStatus.DIPROSES);
        ds.updateShipmentToMenungguKurir();
        ds.setCourier(c1);
        admin.addShipment(ds);

        // softDeleteCourier
        admin.softDeleteCourier(c1.getId());
        Courier fetched = admin.getCourier(c1.getId());
        assertTrue(fetched.isDeleted(), "Courier harus isDeleted=true setelah softDeleteCourier kalau masih ada shipment terkait");

        // loginAsCourier
        assertFalse(admin.loginAsCourier("KurirX"), "loginAsCourier harus false untuk courier yang di-soft delete");

        // loginAsAdmin
        assertTrue(admin.loginAsAdmin("admin"), "loginAsAdmin(\"admin\") harus true");
        assertFalse(admin.loginAsAdmin("bukanAdmin"), "loginAsAdmin(\"bukanAdmin\") harus false");
    }
    
    @Test
    @DisplayName("Test autentikasi dengan username")
    void testAuthenticate() {
        // authenticate dengan username kosong/null
        assertFalse(admin.authenticate(null), "authenticate(null) harus false");
        assertFalse(admin.authenticate("   "), "authenticate(\"\") harus false");

        // authenticate dengan nama courier yang belum ada
        assertFalse(admin.authenticate("NonExistent"), "authenticate untuk nama yang tidak ada harus false");

        // setelah addCourier, authenticate harus true
        Courier c = new Courier("KurirZ", Gender.MALE, "081234567898", null, LocalDate.now());
        admin.addCourier(c);
        assertTrue(admin.authenticate("KurirZ"), "authenticate harus true untuk nama courier yang ada");
    }
    
    @Test
    @DisplayName("Test pencarian Shipment berdasarkan status dan tipe")
    void testSearchShipment() {
        // Tambah beberapa shipment dengan status dan tipe berbeda
        DomesticShipment d1 = new DomesticShipment(
                "Solo", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Gina", "081234567899", "Hank", "081234567900",
                new ArrayList<>(), new ArrayList<>()
        );
        DomesticShipment d2 = new DomesticShipment(
                "Yogyakarta", ShipmentStatus.DIPROSES,
                "Iris", "081234567901", "Jack", "081234567902",
                new ArrayList<>(), new ArrayList<>()
        );
        InternationalShipment i1 = new InternationalShipment(
                "Tokyo", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Ken", "081234567903", "Lara", "081234567904",
                new ArrayList<>(), new ArrayList<>(),
                "TAX999", "/doc.pdf"
        );
        admin.addShipment(d1);
        admin.addShipment(d2);
        admin.addShipment(i1);

        // Cari berdasarkan status MENUNGGU_KONFIRMASI
        List<Shipment> byStatus = admin.searchShipmentByStatus(ShipmentStatus.MENUNGGU_KONFIRMASI);
        assertEquals(2, byStatus.size(), "Harus ada 2 shipment dengan status MENUNGGU_KONFIRMASI");

        // Cari berdasarkan tipe DOMESTIC
        List<Shipment> byType = admin.searchShipmentByType(ShipmentType.DOMESTIC);
        assertEquals(2, byType.size(), "Harus ada 2 shipment tipe DOMESTIC");
    }
    
    @Test
    @DisplayName("Test penghitungan jumlah dan clearAll methods")
    void testCountAndClearAll() {
        // 0 count awal
        assertEquals(0, admin.getCourierCount(), "Awalnya jumlah courier=0");
        assertEquals(0, admin.getParcelCount(), "Awalnya jumlah parcel=0");
        assertEquals(0, admin.getShipmentCount(), "Awalnya jumlah shipment=0");

        // Tambah satu-satu
        Courier c = new Courier("KurirY", Gender.FEMALE, "081234567905", null, LocalDate.now());
        admin.addCourier(c);
        assertEquals(1, admin.getCourierCount(), "Jumlah courier harus 1 setelah satu add");

        Parcel p = new Parcel(5, 5, 5, 100, "Sample");
        admin.addParcel(p);
        assertEquals(1, admin.getParcelCount(), "Jumlah parcel harus 1 setelah satu add");

        DomesticShipment d = new DomesticShipment(
                "Malang", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Mike", "081234567906", "Nina", "081234567907",
                new ArrayList<>(), new ArrayList<>()
        );
        admin.addShipment(d);
        assertEquals(1, admin.getShipmentCount(), "Jumlah shipment harus 1 setelah satu add");

        // Clear all dan cek kembali
        admin.clearAllCouriers();
        admin.clearAllParcels();
        admin.clearAllShipments();
        assertEquals(0, admin.getCourierCount(), "Jumlah courier harus 0 setelah clearAllCouriers");
        assertEquals(0, admin.getParcelCount(), "Jumlah parcel harus 0 setelah clearAllParcels");
        assertEquals(0, admin.getShipmentCount(), "Jumlah shipment harus 0 setelah clearAllShipments");
    }
}