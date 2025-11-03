package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MedicalEvent {
    @SerializedName("OrtherM_ID")
    private int id;
    
    @SerializedName("UserFullname")
    private String userFullname;
    
    @SerializedName("Decription")
    private String description;
    
    @SerializedName("Handle")
    private String handle;
    
    @SerializedName("Is_calLOb")
    private boolean isCallOb;
    
    @SerializedName("Image")
    private String image;
    
    @SerializedName("Video")
    private String video;
    
    @SerializedName("Medical_record")
    private MedicalRecordInfo medicalRecord;
    
    @SerializedName("history")
    private List<EventHistory> history;

    public static class MedicalRecordInfo {
        @SerializedName("Class")
        private String classField;

        public String getClassField() {
            return classField;
        }

        public void setClassField(String classField) {
            this.classField = classField;
        }
    }

    public static class EventHistory {
        @SerializedName("Date_create")
        private String dateCreate;

        public String getDateCreate() {
            return dateCreate;
        }

        public void setDateCreate(String dateCreate) {
            this.dateCreate = dateCreate;
        }
    }

    // Constructors
    public MedicalEvent() {
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserFullname() {
        return userFullname;
    }

    public void setUserFullname(String userFullname) {
        this.userFullname = userFullname;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHandle() {
        return handle;
    }

    public void setHandle(String handle) {
        this.handle = handle;
    }

    public boolean isCallOb() {
        return isCallOb;
    }

    public void setCallOb(boolean callOb) {
        isCallOb = callOb;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public MedicalRecordInfo getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecordInfo medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    public List<EventHistory> getHistory() {
        return history;
    }

    public void setHistory(List<EventHistory> history) {
        this.history = history;
    }
    
    // Helper method to get date
    public String getCreatedAt() {
        if (history != null && !history.isEmpty()) {
            return history.get(0).getDateCreate();
        }
        return "";
    }
    
    // Helper method to get class
    public String getClassField() {
        if (medicalRecord != null) {
            return medicalRecord.getClassField();
        }
        return "";
    }

    // Helper methods for UI
    public String getTitle() {
        // Use description as title if available
        return description != null && !description.isEmpty() ? description : "Sự kiện y tế";
    }

    public String getDate() {
        return getCreatedAt();
    }

    public List<String> getImages() {
        // Parse image string to list if needed
        // For now return null
        return null;
    }

    public List<String> getVideos() {
        // Parse video string to list if needed
        // For now return null
        return null;
    }
}
