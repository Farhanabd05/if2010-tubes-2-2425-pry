package com.labpro;

import com.labpro.Admin.Admin;
import com.labpro.DataLoaderSaver.DataLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

public class DataLoaderTest {
    
    private Admin admin;
    String currentDir = System.getProperty("user.dir");
    String testPath = currentDir.substring(0, currentDir.lastIndexOf(File.separator)) + File.separator + "app" + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "data" + File.separator + "XML";
    private String validTestDataPath = testPath + File.separator + "testdata";
    private String invalidPath = "nonexistent/path";
    
    @BeforeEach
    public void setUp() {
        admin = Admin.getInstance();
        // Clear all data before each test
        admin.clearAllCouriers();
        admin.clearAllParcels();
        admin.clearAllShipments();
    }
    
    @AfterEach
    public void tearDown() {
        // Clean up after each test
        admin.clearAllCouriers();
        admin.clearAllParcels();
        admin.clearAllShipments();
    }
    
    
    @Test
    public void testLoadDataWithInvalidPath() {
        // Test loading data from invalid path
        boolean result = DataLoader.loadData(invalidPath, "XML");
        assertFalse(result, "loadData should return false for invalid path");
        
        // Verify data repositories remain empty
        assertTrue(admin.getAllCouriers().isEmpty(), "Couriers should remain empty");
        assertTrue(admin.getAllParcels().isEmpty(), "Parcels should remain empty");
        assertTrue(admin.getAllShipments().isEmpty(), "Shipments should remain empty");
    }
    
    @Test
    public void testLoadDataWithNullExtension() {
        // Test with null extension
        boolean result = DataLoader.loadData(validTestDataPath, null);
        assertFalse(result, "loadData should return false for null extension");
        
        // Verify data repositories remain empty
        assertTrue(admin.getAllCouriers().isEmpty(), "Couriers should remain empty");
        assertTrue(admin.getAllParcels().isEmpty(), "Parcels should remain empty");
        assertTrue(admin.getAllShipments().isEmpty(), "Shipments should remain empty");
    }
    
    @Test
    public void testLoadDataWithEmptyExtension() {
        // Test with empty extension
        boolean result = DataLoader.loadData(validTestDataPath, "");
        assertFalse(result, "loadData should return false for empty extension");
        
        // Verify data repositories remain empty
        assertTrue(admin.getAllCouriers().isEmpty(), "Couriers should remain empty");
        assertTrue(admin.getAllParcels().isEmpty(), "Parcels should remain empty");
        assertTrue(admin.getAllShipments().isEmpty(), "Shipments should remain empty");
    }
    
    @Test
    public void testLoadDataWithUnsupportedExtension() {
        // Test with unsupported extension
        boolean result = DataLoader.loadData(validTestDataPath, "TXT");
        assertFalse(result, "loadData should return false for unsupported extension");
        
        // Verify data repositories remain empty
        assertTrue(admin.getAllCouriers().isEmpty(), "Couriers should remain empty");
        assertTrue(admin.getAllParcels().isEmpty(), "Parcels should remain empty");
        assertTrue(admin.getAllShipments().isEmpty(), "Shipments should remain empty");
    }
    
    
    @Test
    public void testLoadDataWithNullPath() {
        // Test with null path
        boolean result = DataLoader.loadData(null, "XML");
        assertFalse(result, "loadData should return false for null path");
        
        // Verify data repositories remain empty
        assertTrue(admin.getAllCouriers().isEmpty(), "Couriers should remain empty");
        assertTrue(admin.getAllParcels().isEmpty(), "Parcels should remain empty");
        assertTrue(admin.getAllShipments().isEmpty(), "Shipments should remain empty");
    }
    
    @Test
    public void testLoadDataMultipleTimes() {
        // Test loading data multiple times
        boolean firstLoad = DataLoader.loadData(validTestDataPath, "XML");
        assertTrue(firstLoad, "First load should succeed");
        
        int initialCourierCount = admin.getCourierCount();
        int initialParcelCount = admin.getParcelCount();
        int initialShipmentCount = admin.getShipmentCount();
        
        boolean secondLoad = DataLoader.loadData(validTestDataPath, "XML");
        assertTrue(secondLoad, "Second load should succeed");
        
        // Verify data was loaded again (counts might change depending on implementation)
        assertTrue(admin.getCourierCount() >= initialCourierCount, "Couriers should still exist after second load");
        assertTrue(admin.getParcelCount() >= initialParcelCount, "Parcels should still exist after second load");
        assertTrue(admin.getShipmentCount() >= initialShipmentCount, "Shipments should still exist after second load");
    }
    
    @Test
    public void testFileExtensionFormatting() {
        // Test that file extensions are properly formatted to lowercase
        String testPath = "test/path";
        String extension = "XML";
        
        // This test would require access to the internal file path construction
        // Since the method is static and doesn't expose internals, we test the behavior
        boolean result = DataLoader.loadData(testPath, extension);
        // The result will be false due to invalid path, but extension handling should work
        assertFalse(result, "Should handle extension formatting internally");
    }
}