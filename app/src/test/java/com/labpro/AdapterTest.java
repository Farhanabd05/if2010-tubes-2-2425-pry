package com.labpro;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import com.labpro.Adapter.AdapterToJSONCourier;
import com.labpro.Adapter.AdapterToJSONParcel;
import com.labpro.Adapter.AdapterToJSONShipment;
import com.labpro.Adapter.AdapterToXMLCourier;
import com.labpro.Adapter.AdapterToXMLParcel;
import com.labpro.Adapter.AdapterToXMLShipment;
import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.GenericRepository;
import com.labpro.Logistic.InternationalShipment;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.ShipmentRepository;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Logistic.enums.ShipmentStatus;
import java.time.LocalDate;
import java.util.ArrayList;





public class AdapterTest {
    
    private GenericRepository<Courier> courierRepo;
    private GenericRepository<Parcel> parcelRepo;
    private ShipmentRepository shipmentRepo;
    private Admin admin;
    
    @BeforeEach
    void setUp() {
        courierRepo = new GenericRepository<>(Courier::getId);
        parcelRepo = new GenericRepository<>(Parcel::getId);
        shipmentRepo = new ShipmentRepository();
        admin = Admin.getInstance();
        admin.clearAllCouriers();
        admin.clearAllParcels();
        admin.clearAllShipments();
    }
    
    @Test
    void testXMLCourierAdapterNotNull() {
        AdapterToXMLCourier adapter = new AdapterToXMLCourier();
        assertNotNull(adapter);
    }
    
    @Test
    void testJSONCourierAdapterNotNull() {
        AdapterToJSONCourier adapter = new AdapterToJSONCourier();
        assertNotNull(adapter);
    }
    
    @Test
    void testXMLParcelAdapterNotNull() {
        AdapterToXMLParcel adapter = new AdapterToXMLParcel();
        assertNotNull(adapter);
    }
    
    @Test
    void testJSONParcelAdapterNotNull() {
        AdapterToJSONParcel adapter = new AdapterToJSONParcel();
        assertNotNull(adapter);
    }
    
    @Test
    void testXMLShipmentAdapterNotNull() {
        AdapterToXMLShipment adapter = new AdapterToXMLShipment();
        assertNotNull(adapter);
    }
    
    @Test
    void testJSONShipmentAdapterNotNull() {
        AdapterToJSONShipment adapter = new AdapterToJSONShipment();
        assertNotNull(adapter);
    }
    
    @Test
    void testCourierCreation() {
        Courier courier = new Courier("Test Kurir", Gender.MALE, "08123456789", 
                                    "/path/photo.jpg", LocalDate.of(1990, 1, 1));
        assertNotNull(courier);
        assertEquals("Test Kurir", courier.getName());
        assertEquals(Gender.MALE, courier.getGender());
        assertEquals("08123456789", courier.getPhoneNumber());
        assertFalse(courier.isDeleted());
    }
    
    @Test
    void testParcelCreation() {
        Parcel parcel = new Parcel(1, 10.0, 20.0, 30.0, 500.0, "Elektronik", ParcelStatus.UNREGISTERED, null);
        assertNotNull(parcel);
        assertEquals(1, parcel.getId());
        assertEquals(10.0, parcel.getLength());
        assertEquals(20.0, parcel.getWidth());
        assertEquals(30.0, parcel.getHeight());
        assertEquals(500.0, parcel.getWeight());
        assertEquals("Elektronik", parcel.getItemType());
        assertEquals(ParcelStatus.UNREGISTERED, parcel.getParcelStatus());
    }
    
    @Test
    void testDomesticShipmentCreation() {
        DomesticShipment shipment = new DomesticShipment(
            "Jakarta", ShipmentStatus.MENUNGGU_KONFIRMASI,
            "Pengirim", "08111111111", "Penerima", "08222222222",
            new ArrayList<>(), new ArrayList<>()
        );
        
        assertNotNull(shipment);
        assertEquals("Jakarta", shipment.getDestination());
        assertEquals(ShipmentStatus.MENUNGGU_KONFIRMASI, shipment.getShipmentStatus());
        assertEquals("Pengirim", shipment.getSenderName());
        assertEquals("Penerima", shipment.getReceiverName());
        assertTrue(shipment.getParcels().isEmpty());
        assertTrue(shipment.getLogs().isEmpty());
    }
    
    @Test
    void testInternationalShipmentCreation() {
        InternationalShipment shipment = new InternationalShipment(
            "Singapore", ShipmentStatus.MENUNGGU_KONFIRMASI,
            "Pengirim", "08111111111", "Penerima", "08222222222",
            new ArrayList<>(), new ArrayList<>(), "TAX123", "doc.pdf"
        );
        
        assertNotNull(shipment);
        assertEquals("Singapore", shipment.getDestination());
        assertEquals("TAX123", shipment.getTaxCode());
        assertEquals("doc.pdf", shipment.getFilepath());
    }
    
    @Test
    void testGenericRepositoryAddAndGet() {
        Parcel parcel = new Parcel(1, 10.0, 20.0, 30.0, 500.0, "Test Item", ParcelStatus.UNREGISTERED,null);
        parcelRepo.add(parcel);
        
        assertEquals(1, parcelRepo.size());
        assertNotNull(parcelRepo.get(1));
        assertEquals("Test Item", parcelRepo.get(1).getItemType());
    }
    
    @Test
    void testShipmentRepositoryAddAndGet() {
        DomesticShipment shipment = new DomesticShipment(
            "Test Destination", ShipmentStatus.MENUNGGU_KONFIRMASI,
            "Sender", "08111111111", "Receiver", "08222222222",
            new ArrayList<>(), new ArrayList<>()
        );
        
        shipmentRepo.add(shipment);
        assertEquals(1, shipmentRepo.size());
        assertNotNull(shipmentRepo.get(shipment.getId()));
    }
    
    @Test
    void testParcelStatusChange() {
        Parcel parcel = new Parcel(1, 10.0, 20.0, 30.0, 500.0, "Test Item", ParcelStatus.UNREGISTERED, null);
        assertEquals(ParcelStatus.UNREGISTERED, parcel.getParcelStatus());
        
        parcel.setParcelStatus(ParcelStatus.REGISTERED);
        assertEquals(ParcelStatus.REGISTERED, parcel.getParcelStatus());
    }
    
    @Test
    void testShipmentAddParcel() {
        DomesticShipment shipment = new DomesticShipment(
            "Test Destination", ShipmentStatus.MENUNGGU_KONFIRMASI,
            "Sender", "08111111111", "Receiver", "08222222222",
            new ArrayList<>(), new ArrayList<>()
        );
        
        Parcel parcel = new Parcel(1, 10.0, 20.0, 30.0, 500.0, "Test Item", ParcelStatus.UNREGISTERED, null);
        
        assertTrue(shipment.getParcels().isEmpty());
        shipment.addParcel(parcel);
        assertEquals(1, shipment.getParcels().size());
        assertEquals(ParcelStatus.REGISTERED, parcel.getParcelStatus());
    }
    
    @Test
    void testCourierSoftDelete() {
        Courier courier = new Courier("Test Kurir", Gender.MALE, "08123456789", 
                                    null, LocalDate.of(1990, 1, 1));
        assertFalse(courier.isDeleted());
        
        courier.softDelete();
        assertTrue(courier.isDeleted());
    }
}
