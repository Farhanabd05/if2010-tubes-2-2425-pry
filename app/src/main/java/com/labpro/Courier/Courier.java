package com.labpro.Courier;
import java.time.LocalDate;

public class Courier {
    private static int counter = 0;
    private int id;
    private String name;
    private Gender gender;
    private long phoneNumber;
    private boolean isDeleted;
    private String photoPath;
    // tanggal lahir
    private LocalDate birthDate; // Uncomment if you want to use birth date
    public Courier(String name, Gender gender, long phoneNumber, String photoPath, LocalDate birthDate) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Name cannot be null or empty");
        if (gender == null) throw new IllegalArgumentException("Gender cannot be null");
        if (String.valueOf(phoneNumber).length() < 10 || String.valueOf(phoneNumber).length() > 15) throw new IllegalArgumentException("Phone number must be between 10 and 15 digits");
        if (photoPath == null || photoPath.isEmpty()) throw new IllegalArgumentException("Photo path cannot be null or empty");
        if (birthDate == null) throw new IllegalArgumentException("Birth date cannot be null");
        this.id = ++counter;
        this.name = name;
        this.gender = gender;
        this.phoneNumber = phoneNumber;
        this.isDeleted = false;
        this.photoPath = photoPath;
        this.birthDate = birthDate; // Uncomment if you want to use birth date
    }

    // Getters and Setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Name cannot be null or empty");
        this.name = name;
    }
    public Gender getGender() {
        return gender;
    }
    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public long getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(long phoneNumber) {
        if (String.valueOf(phoneNumber).length() < 10 || String.valueOf(phoneNumber).length() > 15) throw new IllegalArgumentException("Phone number must be between 10 and 15 digits");
        this.phoneNumber = phoneNumber;
    }
    public boolean isDeleted() {
        return isDeleted;
    }
    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
    public String getPhotoPath() {
        return photoPath;
    }
    public void setPhotoPath(String photoPath) {
        if (photoPath == null || photoPath.isEmpty()) throw new IllegalArgumentException("Photo path cannot be null or empty");
        this.photoPath = photoPath;
    }
    public LocalDate getBirthDate() {
        return birthDate; // Uncomment if you want to use birth date
    }
    public void setBirthDate(LocalDate birthDate) {
        if (birthDate == null) throw new IllegalArgumentException("Birth date cannot be null");
        this.birthDate = birthDate; // Uncomment if you want to use birth date
    }

    // Methodes
    public void softDelete() {
        this.isDeleted = true;
    }

    public void restore() {
        this.isDeleted = false;
    }
}


