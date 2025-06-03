package com.labpro.Courier;
import java.time.LocalDate;

public class Courier {
    private static int counter = 0;
    private int id;
    private String name;
    private Gender gender;
    private String phoneNumber;
    private boolean isDeleted;
    private String photoPath;
    private LocalDate birthDate;
    public Courier(String name, Gender gender, String phoneNumber, String photoPath, LocalDate birthDate) {
        this.setId(++counter);
        this.setName(name);
        this.setGender(gender);
        this.setPhoneNumber(phoneNumber);
        this.setPhotoPath(photoPath);
        this.setBirthDate(birthDate);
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
        if (gender == null) throw new IllegalArgumentException("Gender cannot be null");
        this.gender = gender;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() < 10 || phoneNumber.length() > 15) throw new IllegalArgumentException("Phone number must be between 10 and 15 digits");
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
        return birthDate; 
    }
    public void setBirthDate(LocalDate birthDate) {
        if (birthDate == null) throw new IllegalArgumentException("Birth date cannot be null");
        this.birthDate = birthDate; 
    }

    // Methodes
    public void softDelete() {
        this.isDeleted = true;
    }

    public void restore() {
        this.isDeleted = false;
    }
}


