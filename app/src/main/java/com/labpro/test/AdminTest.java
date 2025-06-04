package com.labpro.test;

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
// cara run: mvn compile && mvn exec:java -Dexec.mainClass="com.labpro.test.AdminTest" -Dexec.vmOptions="-ea"
public class AdminTest {
    /**
     * Kelas ini berisi unit test untuk kelas Admin.
     * Tes ini mencakup:
     * 1. Singleton pattern untuk Admin
     * 2. CRUD operasi untuk Courier
     * 3. CRUD operasi untuk Parcel
     * 4. CRUD operasi untuk Shipment
     * 5. Soft delete Courier dan loginAsCourier/loginAsAdmin
     * 6. Autentikasi dengan username
     * 7. Pencarian Shipment berdasarkan status dan tipe
     * 8. Penghitungan jumlah Courier, Parcel, Shipment, dan clearAll methods
     */
    public static void main(String[] args) {
        testSingleton();
        testCourierCRUD();
        testParcelCRUD();
        testShipmentCRUD();
        testSoftDeleteCourierAndLogin();
        testAuthenticate();
        testSearchShipment();
        testCountAndClearAll();
        System.out.println("Semua tes berhasil!");
    }

    // 1. Test getInstance() → memastikan hanya ada satu instance Admin
    private static void testSingleton() {
        Admin a1 = Admin.getInstance();
        Admin a2 = Admin.getInstance();
        assert a1 == a2 : "Admin.getInstance() harus mengembalikan instance yang sama"; 
    }

    // 2. Test CRUD untuk Courier: add, get, contains, update, remove, clearAllCouriers
    private static void testCourierCRUD() {
        Admin admin = Admin.getInstance();
        // Hapus data lama agar mulai dari kondisi bersih
        admin.clearAllCouriers();

        // Buat Courier
        Courier c1 = new Courier("KurirA", Gender.MALE, "081234567890", null, LocalDate.of(1990,1,1));
        Courier c2 = new Courier("KurirB", Gender.FEMALE, "081234567891", null, LocalDate.of(1995,5,5));

        // addCourier
        admin.addCourier(c1);
        admin.addCourier(c2);
        assert admin.containsCourier(c1.getId()) : "Courier c1 harus ada setelah addCourier"; 
        assert admin.containsCourier(c2.getId()) : "Courier c2 harus ada setelah addCourier"; 

        // getCourier
        Courier fetched = admin.getCourier(c1.getId());
        assert fetched != null && fetched.getName().equals("KurirA") : "getCourier harus mengembalikan objek Courier yang benar"; 

        // updateCourier (ubah nama dan telepon)
        c1.setName("KurirA2");
        c1.setPhoneNumber("081234567892");
        admin.updateCourier(c1);
        Courier updated = admin.getCourier(c1.getId());
        assert updated.getName().equals("KurirA2") : "Nama Courier harus ter-update"; 
        assert updated.getPhoneNumber().equals("081234567892") : "Phone number Courier harus ter-update"; 

        // removeCourier
        admin.removeCourier(c2.getId());
        assert !admin.containsCourier(c2.getId()) : "Courier c2 harus terhapus setelah removeCourier"; 

        // clearAllCouriers
        admin.clearAllCouriers();
        assert admin.getAllCouriers().isEmpty() : "Semua courier harus terhapus setelah clearAllCouriers"; 
    }

    // 3. Test CRUD untuk Parcel: add, get, contains, update, remove, clearAllParcels
    private static void testParcelCRUD() {
        Admin admin = Admin.getInstance();
        admin.clearAllParcels();

        // Buat Parcel
        Parcel p1 = new Parcel(10, 20, 30, 500, "Elektronik");
        Parcel p2 = new Parcel(15, 25, 35, 1000, "Pakaian");

        // addParcel
        admin.addParcel(p1);
        admin.addParcel(p2);
        assert admin.containsParcel(p1.getId()) : "Parcel p1 harus ada setelah addParcel"; 
        assert admin.containsParcel(p2.getId()) : "Parcel p2 harus ada setelah addParcel"; 

        // getParcel
        Parcel fetched = admin.getParcel(p2.getId());
        assert fetched != null && fetched.getItemType().equals("Pakaian") : "getParcel harus mengembalikan objek Parcel yang benar";

        // updateParcel (ubah berat dan jenis barang)
        p1.setWeight(750);
        p1.setItemType("Gadget");
        admin.updateParcel(p1);
        Parcel updated = admin.getParcel(p1.getId());
        assert updated.getWeight() == 750.0 : "Weight Parcel harus ter-update";
        assert updated.getItemType().equals("Gadget") : "ItemType Parcel harus ter-update";

        // removeParcel
        admin.removeParcel(p2.getId());
        assert !admin.containsParcel(p2.getId()) : "Parcel p2 harus terhapus setelah removeParcel";

        // clearAllParcels
        admin.clearAllParcels();
        assert admin.getAllParcels().isEmpty() : "Semua parcel harus terhapus setelah clearAllParcels";
    }

    // 4. Test CRUD untuk Shipment: add, get, contains, updateShipment status lewat metode Shipment, remove, clearAllShipments
    private static void testShipmentCRUD() {
        Admin admin = Admin.getInstance();
        admin.clearAllShipments();

        // Buat objek Shipment—di sini kita gunakan DomesticShipment dan InternationalShipment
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
        assert admin.containsShipment(ds.getId()) : "DomesticShipment ds harus ada setelah addShipment";
        assert admin.containsShipment(is.getId()) : "InternationalShipment is harus ada setelah addShipment";

        // getShipment
        Shipment fetched = admin.getShipment(is.getId());
        assert fetched != null && fetched.getDestination().equals("London") : "getShipment harus mengembalikan objek Shipment yang benar";

        // Uji metode di dalam Shipment: update status, addParcel, setCourier, cancelShipment, markAsDelivered, setParcelIfShipmentDeleted
        // Tambahkan 1 parcel ke ds
        Parcel parcel = new Parcel(100, 50, 20, 200, "Barang");
        ds.addParcel(parcel); // otomatis status parcel → REGISTERED
        assert parcel.getParcelStatus() == ParcelStatus.REGISTERED : "Parcel status harus REGISTERED setelah addParcel ke shipment";
        ds.updateShipmentToMenungguKurir(); // dari DIPROSES → MENUNGGU_KURIR
        assert ds.getShipmentStatus() == ShipmentStatus.MENUNGGU_KURIR : "Shipment status harus MENUNGGU_KURIR setelah updateShipmentToMenungguKurir";

        // Set courier ke ds → otomatis status shipment → DIKIRIM
        Courier c = new Courier("KurirC", Gender.MALE, "081234567894", null, LocalDate.now());
        ds.setCourier(c);
        assert ds.getShipmentStatus() == ShipmentStatus.DIKIRIM : "Shipment status harus DIKIRIM setelah setCourier()";
        ds.markAsDelivered(); // DIKIRIM → TIBA_DI_TUJUAN
        assert ds.getShipmentStatus() == ShipmentStatus.TIBA_DI_TUJUAN : "Shipment status harus TIBA_DI_TUJUAN setelah markAsDelivered()";
        // harus add suatu parcel dulu agar shipmentstatusnya menjadi DIPROSES
        is.addParcel(parcel); // otomatis
        // Uji cancelShipment di is: ubah status is → DIKIRIM lebih dulu
        is.updateShipmentToMenungguKurir();
        is.setCourier(c);
        assert is.getShipmentStatus() == ShipmentStatus.DIKIRIM : "Shipment status International harus DIKIRIM setelah setCourier()";
        is.cancelShipment(); // DIKIRIM → GAGAL
        assert is.getShipmentStatus() == ShipmentStatus.GAGAL : "Shipment status harus GAGAL setelah cancelShipment()";

        // removeShipment: sebelum remove, kembalikan status parcel ke UNREGISTERED
        // di sini ds hanya punya 1 parcel, tetapi kita panggil removeShipment
        admin.removeShipment(ds.getId());
        assert !admin.containsShipment(ds.getId()) : "Shipment ds harus terhapus setelah removeShipment";
        // Parcel awalnya sudah memiliki status UNREGISTERED, jadi panggilan removeShipment() memanggil setParcelIfShipmentDeleted()
        assert parcel.getParcelStatus() == ParcelStatus.UNREGISTERED : "Parcel harus UNREGISTERED setelah removeShipment menghapus shipment";

        // clearAllShipments
        admin.clearAllShipments();
        assert admin.getAllShipments().getAll().isEmpty() : "Semua shipment harus terhapus setelah clearAllShipments";
    }

    // 5. Test softDeleteCourier dan loginAsCourier / loginAsAdmin
    private static void testSoftDeleteCourierAndLogin() {
        Admin admin = Admin.getInstance();
        admin.clearAllCouriers();
        admin.clearAllShipments();

        Courier c1 = new Courier("KurirX", Gender.FEMALE, "081234567895", null, LocalDate.now());
        admin.addCourier(c1);

        // Buat Shipment yang menggunakan c1
        DomesticShipment ds = new DomesticShipment(
                "Bandung", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Eve", "081234567896", "Frank", "081234567897",
                new ArrayList<>(), new ArrayList<>()
        );
        ds.addParcel(new Parcel(10, 10, 10, 500, "Barang"));
        ds.updateShipmentToMenungguKurir();
        ds.setCourier(c1); 
        admin.addShipment(ds);

        // softDeleteCourier → karena ada shipment yang masih terkait, maka courier hanya di‐soft delete
        admin.softDeleteCourier(c1.getId());
        Courier fetched = admin.getCourier(c1.getId());
        assert fetched.isDeleted() : "Courier harus isDeleted=true setelah softDeleteCourier kalau masih ada shipment terkait";

        // loginAsCourier → courier sudah di‐soft delete, jadi loginAsCourier harus false
        assert !admin.loginAsCourier("KurirX") : "loginAsCourier harus false untuk courier yang di‐soft delete";

        // loginAsAdmin: nama admin default = "admin"
        assert admin.loginAsAdmin("admin") : "loginAsAdmin(\"admin\") harus true";
        assert !admin.loginAsAdmin("bukanAdmin") : "loginAsAdmin(\"bukanAdmin\") harus false";
    }

    // 6. Test authenticate(username)
    private static void testAuthenticate() {
        Admin admin = Admin.getInstance();
        admin.clearAllCouriers();

        // authenticate dengan username kosong/null → return false
        assert !admin.authenticate(null) : "authenticate(null) harus false";
        assert !admin.authenticate("   ") : "authenticate(\"\") harus false";

        // authenticate dengan nama courier yang belum ada → false
        assert !admin.authenticate("NonExistent") : "authenticate untuk nama yang tidak ada harus false";

        // setelah addCourier, authenticate harus true
        Courier c = new Courier("KurirZ", Gender.MALE, "081234567898", null, LocalDate.now());
        admin.addCourier(c);
        assert admin.authenticate("KurirZ") : "authenticate harus true untuk nama courier yang ada";
    }

    // 7. Test searchShipmentByStatus dan searchShipmentByType
    private static void testSearchShipment() {
        Admin admin = Admin.getInstance();
        admin.clearAllShipments();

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
        // D1 dan I1 status awal MENUNGGU_KONFIRMASI
        assert byStatus.size() == 2 : "Harus ada 2 shipment dengan status MENUNGGU_KONFIRMASI";

        // Cari berdasarkan tipe DOMESTIC
        List<Shipment> byType = admin.searchShipmentByType(ShipmentType.DOMESTIC);
        // D1 dan D2 bertipe DOMESTIC
        assert byType.size() == 2 : "Harus ada 2 shipment tipe DOMESTIC";
    }

    // 8. Test getCourierCount, getParcelCount, getShipmentCount, clearAll... methods
    private static void testCountAndClearAll() {
        Admin admin = Admin.getInstance();

        // Clear semuanya dulu
        admin.clearAllCouriers();
        admin.clearAllParcels();
        admin.clearAllShipments();

        // 0 count
        assert admin.getCourierCount() == 0 : "Awalnya jumlah courier=0";
        assert admin.getParcelCount() == 0 : "Awalnya jumlah parcel=0";
        assert admin.getShipmentCount() == 0 : "Awalnya jumlah shipment=0";

        // Tambah satu‐satu
        Courier c = new Courier("KurirY", Gender.FEMALE, "081234567905", null, LocalDate.now());
        admin.addCourier(c);
        assert admin.getCourierCount() == 1 : "Jumlah courier harus 1 setelah satu add";

        Parcel p = new Parcel(5, 5, 5, 100, "Sample");
        admin.addParcel(p);
        assert admin.getParcelCount() == 1 : "Jumlah parcel harus 1 setelah satu add";

        DomesticShipment d = new DomesticShipment(
                "Malang", ShipmentStatus.MENUNGGU_KONFIRMASI,
                "Mike", "081234567906", "Nina", "081234567907",
                new ArrayList<>(), new ArrayList<>()
        );
        admin.addShipment(d);
        assert admin.getShipmentCount() == 1 : "Jumlah shipment harus 1 setelah satu add";

        // Clear all dan cek kembali
        admin.clearAllCouriers();
        admin.clearAllParcels();
        admin.clearAllShipments();
        assert admin.getCourierCount() == 0 : "Jumlah courier harus 0 setelah clearAllCouriers";
        assert admin.getParcelCount() == 0 : "Jumlah parcel harus 0 setelah clearAllParcels";
        assert admin.getShipmentCount() == 0 : "Jumlah shipment harus 0 setelah clearAllShipments";
    }

}
