package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GuardianVaccineResponse {
    @SerializedName("totalVaccine")
    private int totalVaccine;
    
    @SerializedName("totalNeedConfirm")
    private int totalNeedConfirm;
    
    @SerializedName("histories")
    private List<VaccineData> histories;

    public int getTotalVaccine() {
        return totalVaccine;
    }

    public void setTotalVaccine(int totalVaccine) {
        this.totalVaccine = totalVaccine;
    }

    public int getTotalNeedConfirm() {
        return totalNeedConfirm;
    }

    public void setTotalNeedConfirm(int totalNeedConfirm) {
        this.totalNeedConfirm = totalNeedConfirm;
    }

    public List<VaccineData> getHistories() {
        return histories;
    }

    public void setHistories(List<VaccineData> histories) {
        this.histories = histories;
    }

    public static class VaccineData {
        @SerializedName("user")
        private Student user;
        
        @SerializedName("medicalRecord")
        private MedicalRecord medicalRecord;
        
        @SerializedName("vaccineHistory")
        private List<VaccineHistory> vaccineHistory;

        public Student getUser() {
            return user;
        }

        public void setUser(Student user) {
            this.user = user;
        }

        public MedicalRecord getMedicalRecord() {
            return medicalRecord;
        }

        public void setMedicalRecord(MedicalRecord medicalRecord) {
            this.medicalRecord = medicalRecord;
        }

        public List<VaccineHistory> getVaccineHistory() {
            return vaccineHistory;
        }

        public void setVaccineHistory(List<VaccineHistory> vaccineHistory) {
            this.vaccineHistory = vaccineHistory;
        }
    }
}
