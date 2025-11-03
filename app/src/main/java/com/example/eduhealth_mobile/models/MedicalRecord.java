package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MedicalRecord {
    @SerializedName("ID")
    private int id;
    
    @SerializedName("fullname")
    private String fullname;
    
    @SerializedName("Class")
    private String className;
    
    @SerializedName("dateOfBirth")
    private String dateOfBirth;
    
    @SerializedName("gender")
    private String gender;
    
    @SerializedName("height")
    private double height;
    
    @SerializedName("weight")
    private double weight;
    
    @SerializedName("bloodType")
    private String bloodType;
    
    @SerializedName("chronicDiseases")
    private Object chronicDiseases; // Can be String or List
    
    @SerializedName("allergies")
    private Object allergies; // Can be String or List
    
    @SerializedName("userId")
    private int userId;

    // Constructors
    public MedicalRecord() {
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    // Alias method for Class field
    public String getClassField() {
        return className;
    }

    // Alias method for ID field
    public int getMedicalRecordId() {
        return id;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public Object getChronicDiseases() {
        return chronicDiseases;
    }

    public void setChronicDiseases(Object chronicDiseases) {
        this.chronicDiseases = chronicDiseases;
    }

    public Object getAllergies() {
        return allergies;
    }

    public void setAllergies(Object allergies) {
        this.allergies = allergies;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    // Helper methods to get chronic diseases as string
    public String getChronicDiseasesAsString() {
        if (chronicDiseases instanceof String) {
            return (String) chronicDiseases;
        } else if (chronicDiseases instanceof List) {
            List<?> list = (List<?>) chronicDiseases;
            StringBuilder sb = new StringBuilder();
            for (Object obj : list) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(obj.toString());
            }
            return sb.toString();
        }
        return "";
    }
    
    // Helper methods to get allergies as string
    public String getAllergiesAsString() {
        if (allergies instanceof String) {
            return (String) allergies;
        } else if (allergies instanceof List) {
            List<?> list = (List<?>) allergies;
            StringBuilder sb = new StringBuilder();
            for (Object obj : list) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(obj.toString());
            }
            return sb.toString();
        }
        return "";
    }
}
