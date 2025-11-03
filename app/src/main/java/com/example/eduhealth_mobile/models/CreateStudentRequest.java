package com.example.eduhealth_mobile.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreateStudentRequest {
    @SerializedName("guardianObId")
    private int guardianObId;
    
    @SerializedName("student")
    private StudentInfo student;
    
    @SerializedName("medicalRecord")
    private MedicalRecordInfo medicalRecord;

    public static class StudentInfo {
        @SerializedName("fullname")
        private String fullname;
        
        @SerializedName("dateOfBirth")
        private String dateOfBirth;
        
        @SerializedName("gender")
        private String gender;

        public StudentInfo() {
        }

        public StudentInfo(String fullname, String dateOfBirth, String gender) {
            this.fullname = fullname;
            this.dateOfBirth = dateOfBirth;
            this.gender = gender;
        }

        public String getFullname() {
            return fullname;
        }

        public void setFullname(String fullname) {
            this.fullname = fullname;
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
    }

    public static class MedicalRecordInfo {
        @SerializedName("Class")
        private String classField;
        
        @SerializedName("height")
        private double height;
        
        @SerializedName("weight")
        private double weight;
        
        @SerializedName("bloodType")
        private String bloodType;
        
        @SerializedName("chronicDiseases")
        private List<Disease> chronicDiseases;
        
        @SerializedName("allergies")
        private List<Disease> allergies;

        public static class Disease {
            @SerializedName("name")
            private String name;

            public Disease() {
            }

            public Disease(String name) {
                this.name = name;
            }

            public String getName() {
                return name;
            }

            public void setName(String name) {
                this.name = name;
            }
        }

        public MedicalRecordInfo() {
        }

        public String getClassField() {
            return classField;
        }

        public void setClassField(String classField) {
            this.classField = classField;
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

        public List<Disease> getChronicDiseases() {
            return chronicDiseases;
        }

        public void setChronicDiseases(List<Disease> chronicDiseases) {
            this.chronicDiseases = chronicDiseases;
        }

        public List<Disease> getAllergies() {
            return allergies;
        }

        public void setAllergies(List<Disease> allergies) {
            this.allergies = allergies;
        }
    }

    // Constructors
    public CreateStudentRequest() {
    }

    public CreateStudentRequest(int guardianObId, StudentInfo student, MedicalRecordInfo medicalRecord) {
        this.guardianObId = guardianObId;
        this.student = student;
        this.medicalRecord = medicalRecord;
    }

    // Getters and Setters
    public int getGuardianObId() {
        return guardianObId;
    }

    public void setGuardianObId(int guardianObId) {
        this.guardianObId = guardianObId;
    }

    public StudentInfo getStudent() {
        return student;
    }

    public void setStudent(StudentInfo student) {
        this.student = student;
    }

    public MedicalRecordInfo getMedicalRecord() {
        return medicalRecord;
    }

    public void setMedicalRecord(MedicalRecordInfo medicalRecord) {
        this.medicalRecord = medicalRecord;
    }
}
