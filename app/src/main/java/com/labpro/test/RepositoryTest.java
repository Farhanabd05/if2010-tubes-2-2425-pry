package com.labpro.test;
import java.util.List;
import java.util.Map;

import com.labpro.Logistic.ShipmentRepository;
import com.labpro.Logistic.enums.ShipmentType;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.Shipment;
import java.util.*;

public class RepositoryTest {
    // This class is intended for testing the functionality of repositories.
    // It will contain methods to test various repository operations such as
    // adding, updating, deleting, and searching for entities in the repository.
    ShipmentRepository shipmentRepo = new ShipmentRepository();

    // Example method to test adding an entity
    public void testAddEntity() {
        // Implementation for adding an entity to the repository
        Shipment shipment = new Shipment("Test Dest", ShipmentType.DOMESTIC, ShipmentStatus.MENUNGGU_KONFIRMASI, "Test Sender", "628534567890", "Test Receiver", "6277832983", null, null);
        shipmentRepo.add(shipment);
        assert shipmentRepo.contains(1) : "Shipment should be added successfully";
        System.out.println("✓ testAddEntity passed");
    }

    // Example method to test updating an entity
    public void testUpdateEntity() {
        // Implementation for updating an entity in the repository
        Shipment shipment = shipmentRepo.get(1);
        if (shipment != null) {
            shipment.setSenderName("Updated Name");
            shipmentRepo.update(shipment);
            Shipment updatedShipment = shipmentRepo.get(1);
            assert updatedShipment != null && "Updated Name".equals(updatedShipment.getSenderName()) : "Shipment should be updated successfully";
            System.out.println("✓ testUpdateEntity passed");
        } else {
            assert false : "Shipment with ID 1 does not exist";
        }
    }

    // Example method to test deleting an entity
    public void testDeleteEntity() {
        // Implementation for deleting an entity from the repository
        shipmentRepo.remove(1);
        assert !shipmentRepo.contains(1) : "Shipment should be deleted successfully";
        if( !shipmentRepo.contains(1)) {
            System.out.println("✓ testDeleteEntity passed");
        } else {
            assert false : "Shipment with ID 1 should not exist after deletion";
        }
    }

    // Example method to test searching for entities
    public void testSearchEntities() {
        // Implementation for searching entities in the repository
        Map<String, String> searchCriteria = Map.of(
            "query", "1",
            "type", "ALL",
            "status", "ALL"
        );
        List<Shipment> results = shipmentRepo.search(searchCriteria);
        assert results != null && !results.isEmpty() : "Search should return results";
    }
    public static void main(String[] args) {
        RepositoryTest test = new RepositoryTest();
        test.testAddEntity();
        test.testUpdateEntity();
        test.testDeleteEntity();
        // Add more tests as needed
    }
}
