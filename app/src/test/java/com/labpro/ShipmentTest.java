package com.labpro;

import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.ShipmentLog;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ParcelStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShipmentTest {
        // Data valid untuk reuse
    private final int VALID_ID                = 1;
    private final String VALID_RESI           = "SPX0001";
    private final String VALID_DEST           = "Jakarta";
    private final ShipmentType VALID_TYPE     = ShipmentType.DOMESTIC;
    private final ShipmentStatus VALID_STATUS = ShipmentStatus.MENUNGGU_KONFIRMASI;
    private final LocalDateTime CREATED       = LocalDateTime.now();
    private final LocalDateTime UPDATED       = CREATED.plusHours(1);
    private final String VALID_SENDER_NAME    = "Budi";
    private final String VALID_SENDER_PHONE   = "081234567890";
    private final String VALID_RECEIVER_NAME  = "Siti";
    private final String VALID_RECEIVER_PHONE = "081098765432";
    private final java.util.List<Parcel> VALID_PARCELS =
        Collections.singletonList(
            new Parcel(
                1,
                10, 5, 2,
                500,
                "Elektronik",
                ParcelStatus.REGISTERED, null
            )
        );

    @Test
    void testZeroIdThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                0, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "ID = 0 harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testNullResiThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, null, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "No Resi null harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testEmptyDestinationThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, "",
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "Tujuan kosong harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testNullTypeThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                null, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "Tipe null harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testNullStatusThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, null,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "Status null harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testShortSenderNameThrows() {
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                "AB", VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "Nama pengirim < 3 karakter harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testInvalidSenderPhoneThrows() {
        // Non-digit characters
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, "08AB567890",
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "Telepon pengirim non-digit harus melempar IllegalArgumentException"
        );
        // Panjang < 10
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, "08123",
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "Telepon pengirim <10 digit harus melempar IllegalArgumentException"
        );
        // Panjang > 15
        String longPhone = "08".repeat(8); // 16 digit
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, longPhone,
                VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
                null, VALID_PARCELS, null
            ),
            "Telepon pengirim >15 digit harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testInvalidReceiverPhoneThrows() {
        // Non-digit characters
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, "08AB567890",
                null, VALID_PARCELS, null
            ),
            "Telepon penerima non-digit harus melempar IllegalArgumentException"
        );
        
        // Panjang < 10
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, "08123",
                null, VALID_PARCELS, null
            ),
            "Telepon penerima <10 digit harus melempar IllegalArgumentException"
        );
        
        // Panjang > 15
        String longPhone = "08".repeat(8); // 16 digit
        assertThrows(IllegalArgumentException.class,
            () -> new Shipment(
                VALID_ID, VALID_RESI, VALID_DEST,
                VALID_TYPE, VALID_STATUS,
                CREATED, UPDATED,
                VALID_SENDER_NAME, VALID_SENDER_PHONE,
                VALID_RECEIVER_NAME, longPhone,
                null, VALID_PARCELS, null
            ),
            "Telepon penerima >15 digit harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testFirstConstructorValid() {
        // Test constructor tanpa ID (auto-increment)
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        assertNotNull(shipment);
        assertTrue(shipment.getId() > 0, "ID harus auto-generated > 0");
        assertNotNull(shipment.getResiNumber(), "Resi number harus auto-generated");
        assertTrue(shipment.getResiNumber().startsWith("SPX"), "Resi number harus dimulai dengan SPX");
        assertEquals(VALID_DEST, shipment.getDestination());
        assertEquals(VALID_TYPE, shipment.getShipmentType());
        assertEquals(VALID_STATUS, shipment.getShipmentStatus());
        assertNotNull(shipment.getParcels(), "Parcels list harus diinisialisasi");
        assertNotNull(shipment.getLogs(), "Logs list harus diinisialisasi");
    }

    @Test
    void testAddParcel() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        Parcel parcel = new Parcel(1, 10, 5, 2, 500, "Electronics", ParcelStatus.UNREGISTERED, null);
        shipment.addParcel(parcel);
        
        assertEquals(1, shipment.getParcels().size(), "Harus ada 1 parcel setelah ditambahkan");
        assertEquals(ParcelStatus.REGISTERED, parcel.getParcelStatus(), "Status parcel harus berubah ke REGISTERED");
        assertTrue(shipment.getParcels().contains(parcel), "Parcel harus ada di list");
    }

    @Test
    void testAddParcelNullThrows() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        assertThrows(IllegalArgumentException.class,
            () -> shipment.addParcel(null),
            "Menambahkan parcel null harus melempar IllegalArgumentException"
        );
    }

    @Test
    void testSetCourier() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, ShipmentStatus.MENUNGGU_KURIR,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        Courier courier = new Courier("Test Courier", Gender.MALE, "081234567890", null, LocalDate.now());
        shipment.setCourier(courier);
        
        assertEquals(courier, shipment.getCourier(), "Courier harus ter-set");
        assertEquals(ShipmentStatus.DIKIRIM, shipment.getShipmentStatus(), 
            "Status harus berubah ke DIKIRIM setelah set courier");
    }

    @Test
    void testUpdateShipmentToMenungguKurir() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, ShipmentStatus.DIPROSES,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        shipment.updateShipmentToMenungguKurir();
        assertEquals(ShipmentStatus.MENUNGGU_KURIR, shipment.getShipmentStatus(),
            "Status harus berubah ke MENUNGGU_KURIR");
    }

    @Test
    void testMarkAsDelivered() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, ShipmentStatus.DIKIRIM,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        shipment.markAsDelivered();
        assertEquals(ShipmentStatus.TIBA_DI_TUJUAN, shipment.getShipmentStatus(),
            "Status harus berubah ke TIBA_DI_TUJUAN");
    }

    @Test
    void testCancelShipment() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, ShipmentStatus.DIKIRIM,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        shipment.cancelShipment();
        assertEquals(ShipmentStatus.GAGAL, shipment.getShipmentStatus(),
            "Status harus berubah ke GAGAL setelah dibatalkan");
    }

    @Test
    void testAddLog() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        ShipmentLog log = new ShipmentLog(ShipmentStatus.MENUNGGU_KONFIRMASI, 
            ShipmentStatus.DIPROSES, "Test log");
        shipment.addLog(log);
        
        assertEquals(1, shipment.getLogs().size(), "Harus ada 1 log setelah ditambahkan");
        assertTrue(shipment.getLogs().contains(log), "Log harus ada di list");
    }

    @Test
    void testRemoveParcel() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        Parcel parcel = new Parcel(1, 10, 5, 2, 500, "Electronics", ParcelStatus.UNREGISTERED, null);
        shipment.addParcel(parcel);
        
        assertEquals(1, shipment.getParcels().size(), "Harus ada 1 parcel setelah ditambahkan");
        
        shipment.removeParcel(parcel);
        assertEquals(0, shipment.getParcels().size(), "Parcel harus terhapus dari list");
        assertEquals(ParcelStatus.UNREGISTERED, parcel.getParcelStatus(), 
            "Status parcel harus kembali ke UNREGISTERED");
    }

    @Test
    void testSetParcelIfShipmentDeleted() {
        Parcel parcel1 = new Parcel(1, 10, 5, 2, 500, "Electronics", ParcelStatus.REGISTERED, null);
        Parcel parcel2 = new Parcel(2, 15, 10, 3, 750, "Books", ParcelStatus.REGISTERED, null);
        List<Parcel> parcels = List.of(parcel1, parcel2);
        
        Shipment shipment = new Shipment(
            VALID_ID, VALID_RESI, VALID_DEST,
            VALID_TYPE, VALID_STATUS,
            CREATED, UPDATED,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, parcels, null
        );
        
        shipment.setParcelIfShipmentDeleted();
        
        assertEquals(ParcelStatus.UNREGISTERED, parcel1.getParcelStatus(), 
            "Status parcel1 harus UNREGISTERED");
        assertEquals(ParcelStatus.UNREGISTERED, parcel2.getParcelStatus(), 
            "Status parcel2 harus UNREGISTERED");
    }

    @Test
    void testUnsetCourier() {
        Courier courier = new Courier("Test Courier", Gender.MALE, "081234567890", null, LocalDate.now());
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, ShipmentStatus.DIKIRIM,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        shipment.setCourier(courier);
        assertEquals(courier, shipment.getCourier(), "Courier harus ter-set");
        
        shipment.unsetCourier();
        assertNull(shipment.getCourier(), "Courier harus null setelah unset");
        assertEquals(ShipmentStatus.MENUNGGU_KONFIRMASI, shipment.getShipmentStatus(), 
            "Status harus kembali ke MENUNGGU_KONFIRMASI");
    }

    @Test
    void testResetCounter() {
        // Create a dummy shipment to call resetCounter on an instance
        Shipment dummyShipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        dummyShipment.resetCounter();
        
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        assertEquals(1, shipment.getId(), "ID harus dimulai dari 1 setelah reset counter");
    }

    @Test
    void testSettersUpdateDateUpdate() {
        Shipment shipment = new Shipment(
            VALID_DEST, VALID_TYPE, VALID_STATUS,
            VALID_SENDER_NAME, VALID_SENDER_PHONE,
            VALID_RECEIVER_NAME, VALID_RECEIVER_PHONE,
            null, null
        );
        
        LocalDateTime oldUpdate = shipment.getDateUpdate();
        
        // Test beberapa setter yang harus update date_update
        shipment.setDestination("Bandung");
        assertNotEquals(oldUpdate, shipment.getDateUpdate(), 
            "date_update harus berubah setelah setDestination");
        
        oldUpdate = shipment.getDateUpdate();
        shipment.setSenderName("New Sender");
        assertNotEquals(oldUpdate, shipment.getDateUpdate(), 
            "date_update harus berubah setelah setSenderName");
    }

        @Test
    void testShipmentCreationAndGetters() {
        // Arrange: siapkan data sesuai spesifikasi
        int id            = 1;
        String noResi        = "SPX0001";
        String tujuan        = "Jakarta";
        ShipmentType type    = ShipmentType.DOMESTIC;
        ShipmentStatus status= ShipmentStatus.MENUNGGU_KONFIRMASI;
        LocalDateTime created= LocalDateTime.now();
        LocalDateTime updated= created.plusHours(1);
        String senderName    = "Budi";
        String senderPhone   = "081234567890";
        String receiverName  = "Siti";
        String receiverPhone = "081098765432";

        // Buat satu Parcel dummy
        Parcel parcel = new Parcel(
            1,
            10, 5, 2,
            500,
            "Elektronik",
            ParcelStatus.REGISTERED, null
        );

        List<Parcel> parcels = Collections.singletonList(parcel);

        // Act: instansiasi Shipment
        Shipment shipment = new Shipment(
            id, noResi, tujuan,
            type, status,
            created, updated,
            senderName, senderPhone,
            receiverName, receiverPhone,
            null, parcels, null
        );

        // Assert: semua getter mengembalikan nilai yang sesuai
        assertNotNull(shipment,           "Shipment harus berhasil dibuat");
        assertEquals(id,            shipment.getId(),            "ID pengiriman sesuai");
        assertEquals(noResi,        shipment.getResiNumber(),        "No resi sesuai");
        assertEquals(tujuan,        shipment.getDestination(),   "Tujuan sesuai");
        assertEquals(type,          shipment.getShipmentType(),          "Tipe sesuai");
        assertEquals(status,        shipment.getShipmentStatus(),        "Status sesuai");
        assertEquals(created,       shipment.getDateCreation(),     "Tanggal pembuatan sesuai");
        assertEquals(updated,       shipment.getDateUpdate(),     "Tanggal diperbarui sesuai");
        assertEquals(senderName,    shipment.getSenderName(),    "Nama pengirim sesuai");
        assertEquals(senderPhone,   shipment.getSenderPhone(),   "Telepon pengirim sesuai");
        assertEquals(receiverName,  shipment.getReceiverName(),  "Nama penerima sesuai");
        assertEquals(receiverPhone, shipment.getReceiverPhone(), "Telepon penerima sesuai");
        assertEquals(parcels,       shipment.getParcels(),       "Daftar parsel sesuai");
    }
}
