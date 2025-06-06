package com.labpro.Logistic;
import java.util.Map;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
public class ShipmentRepository extends GenericRepository<Shipment> {

    public ShipmentRepository() {
        super(Shipment::getId);
    }
    /**
     * Searches for shipments based on the provided search criteria.
     * 
     * @param searchCriteria A map containing search criteria such as "query", "type", and "status".
     * @return A list of Shipments that match the search criteria.
     */
    public List<Shipment> search(Map<String, String> searchCriteria) {
        String query = searchCriteria.getOrDefault("query", "");
        String typeStr = searchCriteria.getOrDefault("type", "ALL");
        String statusStr = searchCriteria.getOrDefault("status", "ALL");
        
        return this.getAll().values().stream()
                .filter(shipment -> {
                    // Query filter: match ID if query is provided
                    boolean queryMatch = query.isEmpty() || 
                        Integer.toString(shipment.getId()).contains(query) ||
                        shipment.getResiNumber().toLowerCase().contains(query.toLowerCase()) ||
                        shipment.getDestination().toLowerCase().contains(query.toLowerCase()) ||
                        (shipment.getCourier() != null && shipment.getCourier().getName().toLowerCase().contains(query.toLowerCase())) ||
                        shipment.getSenderName().toLowerCase().contains(query.toLowerCase()) ||
                        shipment.getSenderPhone().toLowerCase().contains(query.toLowerCase()) ||
                        shipment.getReceiverName().toLowerCase().contains(query.toLowerCase()) ||
                        shipment.getReceiverPhone().toLowerCase().contains(query.toLowerCase()) ||
                        shipment.getDateCreation().toString().contains(query) ||
                        shipment.getDateUpdate().toString().contains(query);

                    // Type filter: match if "ALL" or specific type matches
                    boolean typeMatch = typeStr.equals("ALL") ||
                                       shipment.getShipmentType().toString().equals(typeStr);

                    // Status filter: match if "ALL" or specific status matches
                    boolean statusMatch = statusStr.equals("ALL") ||
                                         shipment.getShipmentStatus().toString().equals(statusStr);
                    
                    return queryMatch && typeMatch && statusMatch;
                })
                .collect(Collectors.toList());
    }
    public List<Shipment> getShipmentsByCourierId(int courierId) {
        return this.getAll().values().stream()
                .filter(shipment -> shipment.getCourier() != null && shipment.getCourier().getId() == courierId)
                .collect(Collectors.toList());
    }
}
