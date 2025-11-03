package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;

public class MedicalSent {
    @SerializedName("id")
    private int id;
    
    @SerializedName("User_ID")
    private int userId;
    
    @SerializedName("Guardian_phone")
    private String guardianPhone;
    
    @SerializedName("Class")
    private String classField;
    
    @SerializedName("Image_prescription")
    private String imagePrescription;
    
    @SerializedName("Delivery_time")
    private String deliveryTime;
    
    @SerializedName("Status")
    private String status;
    
    @SerializedName("Notes")
    private String notes;
    
    @SerializedName("create_by")
    private String createBy;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    @SerializedName("updatedAt")
    private String updatedAt;

    // Constructors
    public MedicalSent() {
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getGuardianPhone() {
        return guardianPhone;
    }

    public void setGuardianPhone(String guardianPhone) {
        this.guardianPhone = guardianPhone;
    }

    public String getClassField() {
        return classField;
    }

    public void setClassField(String classField) {
        this.classField = classField;
    }

    public String getImagePrescription() {
        return imagePrescription;
    }

    public void setImagePrescription(String imagePrescription) {
        this.imagePrescription = imagePrescription;
    }

    public String getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(String deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper methods for UI
    public String getStudentName() {
        // This would need to be populated from joined data
        // For now return empty string
        return "";
    }

    public String getMedicineName() {
        // Use notes as medicine name for now
        return notes != null ? notes : "";
    }

    public String getNote() {
        return notes;
    }
}
