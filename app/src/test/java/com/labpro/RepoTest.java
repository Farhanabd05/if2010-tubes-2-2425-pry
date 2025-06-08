package com.labpro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import com.labpro.Logistic.ShipmentRepository;
import com.labpro.Logistic.Shipment;
import com.labpro.Logistic.DomesticShipment;
import com.labpro.Logistic.InternationalShipment;
import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ParcelStatus;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;

public class RepoTest {
    
    private ShipmentRepository shipmentRepo;
    private Shipment domesticShipment;
    private Shipment internationalShipment;
    private Courier testCourier;
    
    @BeforeEach
    void setUp() {
        shipmentRepo = new ShipmentRepository();
        
        // Create test courier
        testCourier = new Courier("Test Courier", Gender.MALE, "081234567890", null, LocalDate.now());
        
        // Create test shipments
        domesticShipment = new DomesticShipment(
            "Jakarta", ShipmentStatus.MENUNGGU_KONFIRMASI,
            "John Doe", "081234567890", "Jane Doe", "081234567891",
            new ArrayList<>(), new ArrayList<>()
        );
        
        internationalShipment = new InternationalShipment(
            "Singapore", ShipmentStatus.MENUNGGU_KONFIRMASI,
            "Alice Smith", "081234567892", "Bob Johnson", "081234567893",
            new ArrayList<>(), new ArrayList<>(),
            "TAX001", "/path/to/doc.pdf"
        );
    }
    
    @Test
    @DisplayName("Test adding shipment to repository")
    void testAddShipment() {
        shipmentRepo.add(domesticShipment);
        
        assertTrue(shipmentRepo.contains(domesticShipment.getId()));
        assertEquals(1, shipmentRepo.size());
    }
    
    @Test
    @DisplayName("Test retrieving shipment from repository")
    void testGetShipment() {
        shipmentRepo.add(domesticShipment);
        
        Shipment retrieved = shipmentRepo.get(domesticShipment.getId());
        
        assertNotNull(retrieved);
        assertEquals(domesticShipment.getId(), retrieved.getId());
        assertEquals("Jakarta", retrieved.getDestination());
    }
    
    @Test
    @DisplayName("Test updating shipment in repository")
    void testUpdateShipment() {
        shipmentRepo.add(domesticShipment);
        
        domesticShipment.setSenderName("Updated Sender");
        shipmentRepo.update(domesticShipment);
        
        Shipment updated = shipmentRepo.get(domesticShipment.getId());
        assertEquals("Updated Sender", updated.getSenderName());
    }
    
    @Test
    @DisplayName("Test removing shipment from repository")
    void testRemoveShipment() {
        shipmentRepo.add(domesticShipment);
        assertTrue(shipmentRepo.contains(domesticShipment.getId()));
        
        shipmentRepo.remove(domesticShipment.getId());
        
        assertFalse(shipmentRepo.contains(domesticShipment.getId()));
        assertEquals(0, shipmentRepo.size());
    }
    
    @Test
    @DisplayName("Test searching shipments by query")
    void testSearchByQuery() {
        shipmentRepo.add(domesticShipment);
        shipmentRepo.add(internationalShipment);
        
        Map<String, String> searchCriteria = Map.of(
            "query", "Jakarta",
            "type", "ALL",
            "status", "ALL"
        );
        
        List<Shipment> results = shipmentRepo.search(searchCriteria);
        
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Jakarta", results.get(0).getDestination());
    }
    
    @Test
    @DisplayName("Test searching shipments by type")
    void testSearchByType() {
        shipmentRepo.add(domesticShipment);
        shipmentRepo.add(internationalShipment);
        
        Map<String, String> searchCriteria = Map.of(
            "query", "",
            "type", "DOMESTIC",
            "status", "ALL"
        );
        
        List<Shipment> results = shipmentRepo.search(searchCriteria);
        
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(ShipmentType.DOMESTIC, results.get(0).getShipmentType());
    }
    
    @Test
    @DisplayName("Test searching shipments by status")
    void testSearchByStatus() {
        shipmentRepo.add(domesticShipment);
        
        // Change status of one shipment
        domesticShipment.setShipmentStatus(ShipmentStatus.DIPROSES);
        shipmentRepo.add(internationalShipment);
        
        Map<String, String> searchCriteria = Map.of(
            "query", "",
            "type", "ALL",
            "status", "DIPROSES"
        );
        
        List<Shipment> results = shipmentRepo.search(searchCriteria);
        
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(ShipmentStatus.DIPROSES, results.get(0).getShipmentStatus());
    }
    
    @Test
    @DisplayName("Test getting all shipments")
    void testGetAllShipments() {
        shipmentRepo.add(domesticShipment);
        shipmentRepo.add(internationalShipment);
        
        Map<Integer, Shipment> allShipments = shipmentRepo.getAll();
        
        assertNotNull(allShipments);
        assertEquals(2, allShipments.size());
        assertTrue(allShipments.containsKey(domesticShipment.getId()));
        assertTrue(allShipments.containsKey(internationalShipment.getId()));
    }
    
    @Test
    @DisplayName("Test getting shipments by courier ID")
    void testGetShipmentsByCourierId() {
        domesticShipment.setCourier(testCourier);
        shipmentRepo.add(domesticShipment);
        shipmentRepo.add(internationalShipment);
        
        List<Shipment> courierShipments = shipmentRepo.getShipmentsByCourierId(testCourier.getId());
        
        assertNotNull(courierShipments);
        assertEquals(1, courierShipments.size());
        assertEquals(testCourier.getId(), courierShipments.get(0).getCourier().getId());
    }
    
    @Test
    @DisplayName("Test repository size")
    void testRepositorySize() {
        assertEquals(0, shipmentRepo.size());
        
        shipmentRepo.add(domesticShipment);
        assertEquals(1, shipmentRepo.size());
        
        shipmentRepo.add(internationalShipment);
        assertEquals(2, shipmentRepo.size());
        
        shipmentRepo.remove(domesticShipment.getId());
        assertEquals(1, shipmentRepo.size());
    }
    
    @Test
    @DisplayName("Test searching with empty query returns all")
    void testSearchEmptyQuery() {
        shipmentRepo.add(domesticShipment);
        shipmentRepo.add(internationalShipment);
        
        Map<String, String> searchCriteria = Map.of(
            "query", "",
            "type", "ALL",
            "status", "ALL"
        );
        
        List<Shipment> results = shipmentRepo.search(searchCriteria);
        
        assertNotNull(results);
        assertEquals(2, results.size());
    }
    
    @Test
    @DisplayName("Test searching with non-existent criteria returns empty")
    void testSearchNonExistent() {
        shipmentRepo.add(domesticShipment);
        shipmentRepo.add(internationalShipment);
        
        Map<String, String> searchCriteria = Map.of(
            "query", "NonExistent",
            "type", "ALL",
            "status", "ALL"
        );
        
        List<Shipment> results = shipmentRepo.search(searchCriteria);
        
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }
    
    @Test
    @DisplayName("Test contains with non-existent ID")
    void testContainsNonExistent() {
        assertFalse(shipmentRepo.contains(999));
    }
    
    @Test
    @DisplayName("Test get with non-existent ID returns null")
    void testGetNonExistent() {
        assertNull(shipmentRepo.get(999));
    }
}
