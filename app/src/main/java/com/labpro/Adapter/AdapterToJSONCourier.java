package com.labpro.Adapter;

import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.Logistic.GenericRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AdapterToJSONCourier {

    // Helper method to escape strings for JSON
    private String escapeJsonString(String value) {
        if (value == null) return "";
        // Basic escaping for quotes, backslashes, and other common characters.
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
        // Pattern for string: "\"key\":\"value\"" -> extract value
        // Pattern for number/boolean: "\"key\":value" -> extract value
        String patternStr;
        if (isStringValue) {
            // Regex to capture string content, attempting to handle escaped quotes: "key"\s*:\s*"([^"\\]*(?:\\.[^"\\]*)*)"
            patternStr = "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"";
        } else {
            // Regex for numbers, booleans (true, false), or null
            patternStr = "\"" + Pattern.quote(key) + "\"\\s*:\\s*([^,}\\]\\s]+)";
        }

        Pattern pattern = Pattern.compile(patternStr);
        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            String matchedValue = matcher.group(1).trim();
            if (isStringValue) {
                // Unescape basic sequences
                return matchedValue.replace("\\\"", "\"")
                                 .replace("\\\\", "\\")
                                 .replace("\\/", "/")
                                 .replace("\\b", "\b")
                                 .replace("\\f", "\f")
                                 .replace("\\n", "\n")
                                 .replace("\\r", "\r")
                                 .replace("\\t", "\t");
            }
            // For non-string values, return as is (e.g., "123", "true", "null")
            return matchedValue;
        }
        System.err.println("Warning: Could not extract value for key '" + key + "' from JSON fragment: " + json.substring(0, Math.min(json.length(), 100)) + "...");
        return null;
    }

    /**
     * Converts a Courier object to its JSON string representation.
     * @param courier The Courier object.
     * @return JSON string representation of the courier.
     */
    public String courierToJSON(Courier courier) {
        if (courier == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":").append(courier.getId()).append(",");
        sb.append("\"name\":\"").append(escapeJsonString(courier.getName())).append("\",");
        sb.append("\"gender\":\"").append(courier.getGender() != null ? courier.getGender().name() : "null").append("\",");
        sb.append("\"phoneNumber\":\"").append(escapeJsonString(courier.getPhoneNumber())).append("\",");
        sb.append("\"photoPath\":\"").append(escapeJsonString(courier.getPhotoPath())).append("\",");
        sb.append("\"dateOfBirth\":\"").append(courier.getBirthDate() != null ? courier.getBirthDate().toString() : "null").append("\",");
        sb.append("\"isDeleted\":").append(courier.isDeleted());
        sb.append("}");
        return sb.toString();
    }

    /**
     * Converts a JSON string to a Courier object.
     * @param json The JSON string.
     * @return A Courier object.
     * @throws IllegalArgumentException if JSON is invalid or essential fields are missing.
     */
    public Courier JSONToCourier(String json) {
        if (json == null || json.isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be null or empty");
        }
        json = json.trim();

        String idStr = getValueFromJson(json, "id", false);
        String name = getValueFromJson(json, "name", true);
        String genderStr = getValueFromJson(json, "gender", true);
        String phoneNumber = getValueFromJson(json, "phoneNumber", true);
        String photoPath = getValueFromJson(json, "photoPath", true);
        String dateOfBirthStr = getValueFromJson(json, "dateOfBirth", true);
        String isDeletedStr = getValueFromJson(json, "isDeleted", false);

        if (idStr == null || name == null || genderStr == null || dateOfBirthStr == null || isDeletedStr == null) {
            throw new IllegalArgumentException("Failed to parse one or more essential fields from Courier JSON: " + json);
        }
        
        LocalDate birthDate = "null".equalsIgnoreCase(dateOfBirthStr) ? null : LocalDate.parse(dateOfBirthStr);
        Gender gender = "null".equalsIgnoreCase(genderStr) ? null : Gender.valueOf(genderStr.toUpperCase());


        return new Courier(
                Integer.parseInt(idStr),
                name,
                gender,
                phoneNumber, 
                photoPath,   
                birthDate,
                Boolean.parseBoolean(isDeletedStr)
        );
    }

    /**
     * Writes all couriers from the repository to a file, one JSON object per line.
     * @param courierRepo The repository of couriers.
     * @param filePath The path to the output file.
     */
    public void writeAllCourier(GenericRepository<Courier> courierRepo, String filePath) {
        if (courierRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Courier courier : courierRepo.getAll().values()) {
                String json = this.courierToJSON(courier);
                writer.write(json);
                writer.newLine(); // Each JSON object on a new line (JSON Lines format)
            }
            System.out.println("All couriers successfully saved to: " + filePath);
        } catch (IOException e) {
            System.err.println("Failed to write JSON file for couriers: " + e.getMessage());
        }
    }

    /**
     * Reads all couriers from a JSON Lines file and populates the repository.
     * @param courierRepo The repository to populate.
     * @param filePath The path to the input file.
     */
    public void readAllCourier(GenericRepository<Courier> courierRepo, String filePath) {
        if (courierRepo == null || filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("Repository and file path cannot be null or empty");
        }
        courierRepo.clear(); 
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || !line.startsWith("{") || !line.endsWith("}")) {
                    continue;
                }
                try {
                    Courier courier = this.JSONToCourier(line);
                    if (courier != null) {
                        courierRepo.add(courier);
                    }
                } catch (IllegalArgumentException e) {
                    System.err.println("Skipping invalid courier JSON object: " + e.getMessage() + " - JSON: " + line);
                }
            }
            System.out.println("All couriers successfully loaded from: " + filePath);
        } catch (FileNotFoundException e) {
            System.err.println("JSON file for couriers not found: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Failed to read JSON file for couriers: " + e.getMessage());
        }
    }
}