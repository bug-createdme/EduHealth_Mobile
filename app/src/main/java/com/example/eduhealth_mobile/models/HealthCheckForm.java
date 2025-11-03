package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;

public class HealthCheckForm {
    @SerializedName("Form_ID")
    private int formId;
    
    @SerializedName("Student_ID")
    private int studentId;
    
    @SerializedName("FullName")
    private String fullName;
    
    @SerializedName("Class")
    private String classField;
    
    @SerializedName("School_Year")
    private String schoolYear;
    
    @SerializedName("Status")
    private String status; // pending, approved, checked, rejected
    
    @SerializedName("Created_At")
    private String createdAt;
    
    @SerializedName("Is_NeedMeet")
    private boolean isNeedMeet;

    // Constructors
    public HealthCheckForm() {
    }

    // Getters and Setters
    public int getFormId() {
        return formId;
    }

    public void setFormId(int formId) {
        this.formId = formId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getClassField() {
        return classField;
    }

    public void setClassField(String classField) {
        this.classField = classField;
    }

    public String getSchoolYear() {
        return schoolYear;
    }

    public void setSchoolYear(String schoolYear) {
        this.schoolYear = schoolYear;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isNeedMeet() {
        return isNeedMeet;
    }

    public void setNeedMeet(boolean needMeet) {
        isNeedMeet = needMeet;
    }

    // Helper methods
    public String getStatusText() {
        switch (status != null ? status.toLowerCase() : "") {
            case "pending":
                return "Chờ duyệt";
            case "approved":
                return "Đã duyệt";
            case "checked":
                return "Đã khám";
            case "rejected":
                return "Từ chối";
            default:
                return status;
        }
    }

    public int getStatusColor() {
        switch (status != null ? status.toLowerCase() : "") {
            case "pending":
                return 0xFFFFA726; // Orange
            case "approved":
                return 0xFF66BB6A; // Green
            case "checked":
                return 0xFF42A5F5; // Blue
            case "rejected":
                return 0xFFEF5350; // Red
            default:
                return 0xFF9E9E9E; // Grey
        }
    }
}
