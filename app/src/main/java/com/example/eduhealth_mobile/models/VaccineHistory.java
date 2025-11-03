package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;

public class VaccineHistory {
    @SerializedName("VH_ID")
    private int id;
    
    @SerializedName("Vaccine_name")
    private String vaccineName;
    
    @SerializedName("Vaccince_type")
    private String vaccineType;
    
    @SerializedName("Date_injection")
    private String dateInjection;
    
    @SerializedName("Status")
    private String status;
    
    @SerializedName("note_affter_injection")
    private String noteAfterInjection;
    
    @SerializedName("batch_number")
    private String batchNumber;
    
    @SerializedName("image_after_injection")
    private String imageAfterInjection;
    
    @SerializedName("student")
    private Student student;

    // Constructors
    public VaccineHistory() {
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public void setVaccineName(String vaccineName) {
        this.vaccineName = vaccineName;
    }

    public String getVaccineType() {
        return vaccineType;
    }

    public void setVaccineType(String vaccineType) {
        this.vaccineType = vaccineType;
    }

    public String getDateInjection() {
        return dateInjection;
    }

    public void setDateInjection(String dateInjection) {
        this.dateInjection = dateInjection;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNoteAfterInjection() {
        return noteAfterInjection;
    }

    public void setNoteAfterInjection(String noteAfterInjection) {
        this.noteAfterInjection = noteAfterInjection;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getImageAfterInjection() {
        return imageAfterInjection;
    }

    public void setImageAfterInjection(String imageAfterInjection) {
        this.imageAfterInjection = imageAfterInjection;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }
    
    // Alias methods for adapter compatibility
    public int getVH_ID() {
        return id;
    }
    
    public String getVaccinceType() {
        return vaccineType;
    }
}
