package com.labpro.Logistic;

public class ShipmentRepository extends GenericRepository<Shipment> {

    public ShipmentRepository() {
        super(Shipment::getId);
    }

    // Additional methods specific to ShipmentC can be added here
    // For example, methods to filter shipments by status, date, etc.
    
}
