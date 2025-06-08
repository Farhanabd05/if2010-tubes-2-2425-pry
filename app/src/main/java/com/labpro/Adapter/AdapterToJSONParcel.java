package com.labpro.Adapter;

import com.labpro.Logistic.Parcel;
import com.labpro.Logistic.GenericRepository;
import com.labpro.Logistic.enums.ParcelStatus;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdapterToJSONParcel {

    // Helper method to escape strings for JSON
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

    // Helper method to extract a value for a given key from a JSON string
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
        System.err.println("Warning: Could not extract value for key '" + key + "' from JSON fragment: " + json.substring(0, Math.min(json.length(), 100)) + "...");
        return null;
    }

    /**
     * Converts a Parcel object to its JSON string representation.
     * @param parcel The Parcel object.
     * @return JSON string representation of the parcel.
     */
    public String parcelToJSON(Parcel parcel) {
        if (parcel == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(parcel.getId()).append(",");
        sb.append("\"length\":").append(parcel.getLength()).append(",");
        sb.append("\"width\":").append(parcel.getWidth()).append(",");
        sb.append("\"height\":").append(parcel.getHeight()).append(",");
        sb.append("\"weight\":").append(parcel.getWeight()).append(",");
        sb.append("\"itemType\":\"").append(escapeJsonString(parcel.getItemType())).append("\",");
        sb.append("\"status\":\"").append(parcel.getParcelStatus() != null ? parcel.getParcelStatus().name() : "null").append("\"");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Converts a JSON string to a Parcel object.
     * @param json The JSON string.
     * @return A Parcel object.
     * @throws IllegalArgumentException if JSON is invalid or essential fields are missing.
     */
    public Parcel JSONToParcel(String json) {
        if (json == null || json.isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be null or empty");
        }
        json = json.trim();

        String idStr = getValueFromJson(json, "id", false);
        String lengthStr = getValueFromJson(json, "length", false);
        String widthStr = getValueFromJson(json, "width", false);
        String heightStr = getValueFromJson(json, "height", false);
        String weightStr = getValueFromJson(json, "weight", false);
        String itemType = getValueFromJson(json, "itemType", true);
        String statusStr = getValueFromJson(json, "status", true);
        String barcodePath = getValueFromJson(json, "barcodePath", true);
        if (idStr == null || lengthStr == null || widthStr == null || heightStr == null || weightStr == null || itemType == null || statusStr == null || barcodePath == null) {
            throw new IllegalArgumentException("Failed to parse one or more essential fields from Parcel JSON: " + json);
        }
        
        ParcelStatus status = "null".equalsIgnoreCase(statusStr) ? null : ParcelStatus.valueOf(statusStr.toUpperCase());

        return new Parcel(
                Integer.parseInt(idStr),
                Double.parseDouble(lengthStr),
                Double.parseDouble(widthStr),
                Double.parseDouble(heightStr),
                Double.parseDouble(weightStr),
                itemType,
                status,
                barcodePath.isEmpty() ? null : barcodePath
        );
    }

    /**
     * Writes all parcels from the repository to a file, one JSON object per line.
     * @param parcelRepo The repository of parcels.
     * @param filePath The path to the output file.
     */
    public void writeAllParcel(GenericRepository<Parcel> parcelRepo, String filePath) {
        if (parcelRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Parcel parcel : parcelRepo.getAll().values()) {
                String json = this.parcelToJSON(parcel);
                writer.write(json);
                writer.newLine(); // Each JSON object on a new line
            }
            System.out.println("All parcels successfully saved to: " + filePath);
        } catch (IOException e) {
            System.err.println("Failed to write JSON file for parcels: " + e.getMessage());
        }
    }

    /**
     * Reads all parcels from a JSON Lines file and populates the repository.
     * @param parcelRepo The repository to populate.
     * @param filePath The path to the input file.
     */
    public void readAllParcel(GenericRepository<Parcel> parcelRepo, String filePath) {
        if (parcelRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        parcelRepo.clear(); 
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                 if (line.isEmpty() || !line.startsWith("{") || !line.endsWith("}")) {
                    continue;
                }
                try {
                    Parcel parcel = this.JSONToParcel(line);
                    if (parcel != null) {
                        parcelRepo.add(parcel);
                    }
                } catch (IllegalArgumentException e) {
                     System.err.println("Skipping invalid parcel JSON object: " + e.getMessage() + " - JSON: " + line);
                }
            }
            System.out.println("All parcels successfully loaded from: " + filePath);
        } catch (FileNotFoundException e) {
            System.err.println("JSON file for parcels not found: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Failed to read JSON file for parcels: " + e.getMessage());
        }
    }
}
