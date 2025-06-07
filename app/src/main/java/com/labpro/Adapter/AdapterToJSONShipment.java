package com.labpro.Adapter;

import com.labpro.Admin.Admin; 
import com.labpro.Courier.Courier;
import com.labpro.Logistic.*;
import com.labpro.Logistic.enums.ShipmentStatus;
import com.labpro.Logistic.enums.ShipmentType;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdapterToJSONShipment {

    private String escapeJsonString(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\b", "\\b")
                    .replace("\f", "\\f")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
    
    private String getValueFromJson(String json, String key, boolean isStringValue) {
        String patternStr;
        if (isStringValue) {
            patternStr = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"";
        } else {
            patternStr = "\"" + Pattern.quote(key) + "\"\\s*:\\s*([^,}\\]\\s]+)";
        }

        Pattern pattern = Pattern.compile(patternStr);
        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            String matchedValue = matcher.group(1).trim();
            if (isStringValue) {
                 return matchedValue.replace("\\\"", "\"")
                                 .replace("\\\\", "\\")
                                 .replace("\\/", "/")
                                 .replace("\\b", "\b")
                                 .replace("\\f", "\f")
                                 .replace("\\n", "\n")
                                 .replace("\\r", "\r")
                                 .replace("\\t", "\t");
            }
            return matchedValue; 
        }
        System.err.println("Warning: Could not extract value for key '" + key + "' from JSON fragment: " + json.substring(0, Math.min(json.length(),100)) + "...");
        return null;
    }

    /**
     * Converts a Shipment object to its JSON string representation.
     * @param shipment The Shipment object.
     * @return JSON string representation of the shipment.
     */
    public String shipmentToJSON(Shipment shipment) {
        if (shipment == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(shipment.getId()).append(",");
        sb.append("\"resiNumber\":\"").append(escapeJsonString(shipment.getResiNumber())).append("\",");
        sb.append("\"destination\":\"").append(escapeJsonString(shipment.getDestination())).append("\",");
        sb.append("\"shipmentStatus\":\"").append(shipment.getShipmentStatus() != null ? shipment.getShipmentStatus().name() : "null").append("\",");
        sb.append("\"senderName\":\"").append(escapeJsonString(shipment.getSenderName())).append("\",");
        sb.append("\"senderPhone\":\"").append(escapeJsonString(shipment.getSenderPhone())).append("\",");
        sb.append("\"receiverName\":\"").append(escapeJsonString(shipment.getReceiverName())).append("\",");
        sb.append("\"receiverPhone\":\"").append(escapeJsonString(shipment.getReceiverPhone())).append("\",");
        sb.append("\"dateCreation\":\"").append(shipment.getDateCreation() != null ? shipment.getDateCreation().toString() : "null").append("\",");
        sb.append("\"dateUpdate\":\"").append(shipment.getDateUpdate() != null ? shipment.getDateUpdate().toString() : "null").append("\",");
        sb.append("\"courierId\":").append(shipment.getCourier() != null ? shipment.getCourier().getId() : "null").append(",");

        sb.append("\"parcels\":[");
        List<Parcel> parcels = shipment.getParcels();
        if (parcels != null) {
            for (int i = 0; i < parcels.size(); i++) {
                sb.append(parcels.get(i).getId());
                if (i < parcels.size() - 1) {
                    sb.append(",");
                }
            }
        }
        sb.append("],");

        sb.append("\"logs\":[");
        List<ShipmentLog> logs = shipment.getLogs();
        if (logs != null) {
            for (int i = 0; i < logs.size(); i++) {
                ShipmentLog log = logs.get(i);
                sb.append("{");
                sb.append("\"oldShipmentStatus\":\"").append(log.getOldShipmentStatus() != null ? log.getOldShipmentStatus().name() : "null").append("\",");
                sb.append("\"newShipmentStatus\":\"").append(log.getNewShipmentStatus() != null ? log.getNewShipmentStatus().name() : "null").append("\",");
                sb.append("\"timestamp\":\"").append(log.getTimestamp() != null ? log.getTimestamp().toString() : "null").append("\",");
                sb.append("\"msg\":\"").append(escapeJsonString(log.getMsg())).append("\"");
                sb.append("}");
                if (i < logs.size() - 1) {
                    sb.append(",");
                }
            }
        }
        sb.append("],");

        if (shipment.getShipmentType() == ShipmentType.DOMESTIC) {
            sb.append("\"shipmentType\":\"DOMESTIC\"");
        } else if (shipment.getShipmentType() == ShipmentType.INTERNATIONAL) {
            InternationalShipment is = (InternationalShipment) shipment;
            sb.append("\"shipmentType\":\"INTERNATIONAL\",");
            sb.append("\"taxCode\":\"").append(escapeJsonString(is.getTaxCode())).append("\",");
            sb.append("\"filepath\":\"").append(escapeJsonString(is.getFilepath())).append("\"");
        } else {
            throw new IllegalArgumentException("Unknown shipment type: " + shipment.getShipmentType());
        }

        sb.append("}");
        return sb.toString();
    }
    
    private List<Integer> parseJsonIntArray(String jsonArrayContent) {
        List<Integer> list = new ArrayList<>();
        if (jsonArrayContent == null || jsonArrayContent.trim().isEmpty()) {
            return list;
        }
        String[] items = jsonArrayContent.trim().split(",");
        for (String item : items) {
            if (!item.trim().isEmpty()) {
                 try {
                    list.add(Integer.parseInt(item.trim()));
                } catch (NumberFormatException e) {
                    System.err.println("Warning: Skipping non-integer value '" + item + "' in integer array.");
                }
            }
        }
        return list;
    }
    private String extractJsonArrayContent(String json, String key) {
        String arrayPatternStr = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\\[([^\\]]*)\\]";
        Pattern pattern = Pattern.compile(arrayPatternStr);
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1); 
        }
        System.err.println("Warning: Could not extract array content for key '" + key + "'");
        return null; 
    }
    private List<String> splitJsonObjects(String jsonObjectsString) {
        List<String> objects = new ArrayList<>();
        if (jsonObjectsString == null || jsonObjectsString.trim().isEmpty()) {
            return objects;
        }

        int braceBalance = 0;
        int objectStartIndex = -1;
        boolean inString = false;

        for (int i = 0; i < jsonObjectsString.length(); i++) {
            char c = jsonObjectsString.charAt(i);

            if (c == '"' && (i == 0 || jsonObjectsString.charAt(i-1) != '\\')) { 
                inString = !inString;
            }

            if (!inString) {
                if (c == '{') {
                    if (braceBalance == 0) {
                        objectStartIndex = i; 
                    }
                    braceBalance++;
                } else if (c == '}') {
                    braceBalance--;
                    if (braceBalance == 0 && objectStartIndex != -1) {
                        objects.add(jsonObjectsString.substring(objectStartIndex, i + 1));
                        objectStartIndex = -1; 
                    }
                }
            }
        }
        return objects;
    }


    /**
     * Converts a JSON string to a Shipment object.
     * @param json The JSON string.
     * @return A Shipment object.
     * @throws IllegalArgumentException if JSON is invalid or essential fields are missing.
     */
    public Shipment JSONToShipment(String json) {
        if (json == null || json.isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be null or empty");
        }
        json = json.trim();

        String shipmentType = getValueFromJson(json, "shipmentType", true);
        if (shipmentType == null) {
            throw new IllegalArgumentException("shipmentType not found in JSON: " + json);
        }

        String idStr = getValueFromJson(json, "id", false);
        String resiNumber = getValueFromJson(json, "resiNumber", true);
        String destination = getValueFromJson(json, "destination", true);
        String statusStr = getValueFromJson(json, "shipmentStatus", true);
        String senderName = getValueFromJson(json, "senderName", true);
        String senderPhone = getValueFromJson(json, "senderPhone", true);
        String receiverName = getValueFromJson(json, "receiverName", true);
        String receiverPhone = getValueFromJson(json, "receiverPhone", true);
        String dateCreationStr = getValueFromJson(json, "dateCreation", true);
        String dateUpdateStr = getValueFromJson(json, "dateUpdate", true);
        String courierIdStr = getValueFromJson(json, "courierId", false);


        if (idStr == null || shipmentType == null || resiNumber == null /* add other essential checks */) {
             throw new IllegalArgumentException("Essential field(s) missing in Shipment JSON: " + json.substring(0, Math.min(json.length(), 200)));
        }
        
        int id = Integer.parseInt(idStr);
        ShipmentStatus status = "null".equalsIgnoreCase(statusStr) ? null : ShipmentStatus.valueOf(statusStr.toUpperCase());
        LocalDateTime dateCreation = "null".equalsIgnoreCase(dateCreationStr) ? null : LocalDateTime.parse(dateCreationStr);
        LocalDateTime dateUpdate = "null".equalsIgnoreCase(dateUpdateStr) ? null : LocalDateTime.parse(dateUpdateStr);


        Shipment shipment;
        Admin admin = Admin.getInstance(); 

        if ("DOMESTIC".equalsIgnoreCase(shipmentType)) {
            shipment = new DomesticShipment(id, resiNumber, destination, status, dateCreation, dateUpdate,
                                            senderName, senderPhone, receiverName, receiverPhone,
                                            null, null, null);
        } else if ("INTERNATIONAL".equalsIgnoreCase(shipmentType)) {
            String taxCode = getValueFromJson(json, "taxCode", true);
            String filepath = getValueFromJson(json, "filepath", true);
            shipment = new InternationalShipment(id, resiNumber, destination, status, dateCreation, dateUpdate,
                                                 senderName, senderPhone, receiverName, receiverPhone,
                                                 null, null, null, taxCode, filepath); 
        } else {
            throw new IllegalArgumentException("Unknown shipmentType: " + shipmentType);
        }

        if (courierIdStr != null && !"null".equalsIgnoreCase(courierIdStr)) {
            try {
                int cId = Integer.parseInt(courierIdStr);
                Courier courier = admin.getAllCouriers().get(cId);
                if (courier != null) shipment.loadCourier(courier);
                else System.err.println("Warning: Courier ID " + cId + " not found for shipment " + id);
            } catch (NumberFormatException e) {
                 System.err.println("Warning: Invalid Courier ID format '" + courierIdStr + "' for shipment " + id);
            }
        }

        String parcelsJsonContent = extractJsonArrayContent(json, "parcels");
        List<Integer> parcelIds = parseJsonIntArray(parcelsJsonContent);
        GenericRepository<Parcel> parcelRepo = admin.getAllParcels();
        if (shipment.getParcels() == null && shipment instanceof DomesticShipment) {
        } else if (shipment.getParcels() == null && shipment instanceof InternationalShipment) {
        }


        for (Integer parcelId : parcelIds) {
            Parcel parcel = parcelRepo.get(parcelId);
            if (parcel != null) shipment.loadParcel(parcel);
            else System.err.println("Warning: Parcel ID " + parcelId + " not found for shipment " + id);
        }

        String logsJsonArrayStr = extractJsonArrayContent(json, "logs");
        List<String> logObjectStrings = splitJsonObjects(logsJsonArrayStr);
        if (shipment.getLogs() == null && shipment instanceof DomesticShipment) {
        } else if (shipment.getLogs() == null && shipment instanceof InternationalShipment) {
        }


        for (String logJson : logObjectStrings) {
            if (logJson.trim().isEmpty()) continue;
            String oldStatusLogStr = getValueFromJson(logJson, "oldShipmentStatus", true);
            String newStatusLogStr = getValueFromJson(logJson, "newShipmentStatus", true);
            String timestampLogStr = getValueFromJson(logJson, "timestamp", true);
            String msgLog = getValueFromJson(logJson, "msg", true);

            if (oldStatusLogStr != null && newStatusLogStr != null && timestampLogStr != null && msgLog != null &&
                !"null".equalsIgnoreCase(oldStatusLogStr) && !"null".equalsIgnoreCase(newStatusLogStr) && !"null".equalsIgnoreCase(timestampLogStr)) {
                try {
                    ShipmentLog shipLog = new ShipmentLog(
                        LocalDateTime.parse(timestampLogStr),
                        ShipmentStatus.valueOf(oldStatusLogStr.toUpperCase()),
                        ShipmentStatus.valueOf(newStatusLogStr.toUpperCase()),
                        msgLog
                    );
                    shipment.addLog(shipLog); 
                } catch (Exception e) {
                    System.err.println("Error parsing a shipment log: " + logJson + " - " + e.getMessage());
                }
            } else {
                 System.err.println("Skipping shipment log due to missing fields: " + logJson);
            }
        }
        return shipment;
    }


    /**
     * Writes all shipments from the repository to a file as a single JSON array.
     * @param shipmentRepo The repository of shipments.
     * @param filePath The path to the output file.
     */
    public void writeAllShipment(ShipmentRepository shipmentRepo, String filePath) {
        if (shipmentRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("["); // Start of JSON array
            writer.newLine();

            boolean first = true;
            for (Shipment shipment : shipmentRepo.getAll().values()) {
                if (!first) {
                    writer.write(",");
                    writer.newLine();
                }
                String json = this.shipmentToJSON(shipment);
                writer.write(json);
                writer.newLine();
                first = false;
            }
            writer.write("]"); // End of JSON array
            System.out.println("All shipments successfully saved to: " + filePath);
        } catch (IOException e) {
            System.err.println("Failed to write JSON file for shipments: " + e.getMessage());
        }
    }

    /**
     * Reads all shipments from a JSON array file and populates the repository.
     * @param shipmentRepo The repository to populate.
     * @param filePath The path to the input file.
     */
    public void readAllShipment(ShipmentRepository shipmentRepo, String filePath) {
        if (shipmentRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        shipmentRepo.clear();

        StringBuilder jsonContentBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                jsonContentBuilder.append(line.trim()); 
            }
        } catch (FileNotFoundException e) {
            System.err.println("JSON file for shipments not found: " + e.getMessage());
            return;
        } catch (IOException e) {
            System.err.println("Failed to read JSON file for shipments: " + e.getMessage());
            return;
        }

        String fullJsonArray = jsonContentBuilder.toString();
        if (!fullJsonArray.startsWith("[") || !fullJsonArray.endsWith("]")) {
            System.err.println("Invalid JSON array format in shipment file. Content: " + fullJsonArray.substring(0, Math.min(fullJsonArray.length(), 200)));
            return;
        }

        String objectsString = fullJsonArray.substring(1, fullJsonArray.length() - 1).trim();
        if (objectsString.isEmpty()) {
            System.out.println("No shipments found in the file.");
            return;
        }
        
        List<String> shipmentJsonObjects = splitJsonObjects(objectsString);

        for (String shipmentJson : shipmentJsonObjects) {
            if (shipmentJson.trim().isEmpty()) continue;
            try {
                Shipment shipment = this.JSONToShipment(shipmentJson.trim());
                if (shipment != null) {
                    shipmentRepo.add(shipment);
                }
            } catch (Exception e) { 
                System.err.println("Error parsing a shipment from JSON: " + e.getMessage() + ". JSON: " + shipmentJson.substring(0, Math.min(100, shipmentJson.length())));
            }
        }
        System.out.println("All shipments successfully loaded from: " + filePath);
    }
}
