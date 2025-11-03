package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;

public class HealthCheckResult {
    @SerializedName("Form_ID")
    private int formId;
    
    @SerializedName("HC_ID")
    private int hcId;
    
    @SerializedName("Student_ID")
    private int studentId;
    
    @SerializedName("Height")
    private double height;
    
    @SerializedName("Weight")
    private double weight;
    
    @SerializedName("Blood_Pressure")
    private String bloodPressure;
    
    @SerializedName("Vision_Left")
    private double visionLeft;
    
    @SerializedName("Vision_Right")
    private double visionRight;
    
    @SerializedName("Dental_Status")
    private String dentalStatus;
    
    @SerializedName("ENT_Status")
    private String entStatus;
    
    @SerializedName("Skin_Status")
    private String skinStatus;
    
    @SerializedName("General_Conclusion")
    private String generalConclusion;
    
    @SerializedName("Is_need_meet")
    private boolean isNeedMeet;
    
    @SerializedName("Is_confirmed_by_guardian")
    private boolean isConfirmedByGuardian;
    
    @SerializedName("createdAt")
    private String createdAt;
    
    @SerializedName("updatedAt")
    private String updatedAt;
    
    @SerializedName("GuardianUserId")
    private Integer guardianUserId;
    
    @SerializedName("Created_By")
    private Integer createdBy;
    
    @SerializedName("image")
    private String image;
    
    @SerializedName("status")
    private String status;

    // Constructors
    public HealthCheckResult() {
    }

    // Getters and Setters
    public int getFormId() {
        return formId;
    }

    public void setFormId(int formId) {
        this.formId = formId;
    }

    public int getHcId() {
        return hcId;
    }

    public void setHcId(int hcId) {
        this.hcId = hcId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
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

    public String getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure;
    }

    public double getVisionLeft() {
        return visionLeft;
    }

    public void setVisionLeft(double visionLeft) {
        this.visionLeft = visionLeft;
    }

    public double getVisionRight() {
        return visionRight;
    }

    public void setVisionRight(double visionRight) {
        this.visionRight = visionRight;
    }

    public String getDentalStatus() {
        return dentalStatus;
    }

    public void setDentalStatus(String dentalStatus) {
        this.dentalStatus = dentalStatus;
    }

    public String getEntStatus() {
        return entStatus;
    }

    public void setEntStatus(String entStatus) {
        this.entStatus = entStatus;
    }

    public String getSkinStatus() {
        return skinStatus;
    }

    public void setSkinStatus(String skinStatus) {
        this.skinStatus = skinStatus;
    }

    public String getGeneralConclusion() {
        return generalConclusion;
    }

    public void setGeneralConclusion(String generalConclusion) {
        this.generalConclusion = generalConclusion;
    }

    public boolean isNeedMeet() {
        return isNeedMeet;
    }

    public void setNeedMeet(boolean needMeet) {
        isNeedMeet = needMeet;
    }

    public boolean isConfirmedByGuardian() {
        return isConfirmedByGuardian;
    }

    public void setConfirmedByGuardian(boolean confirmedByGuardian) {
        isConfirmedByGuardian = confirmedByGuardian;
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

    public Integer getGuardianUserId() {
        return guardianUserId;
    }

    public void setGuardianUserId(Integer guardianUserId) {
        this.guardianUserId = guardianUserId;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
