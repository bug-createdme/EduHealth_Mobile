package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.MedicalSent;
import com.example.eduhealth_mobile.repositories.MedicalSentRepository;

import java.util.List;

import okhttp3.MultipartBody;

/**
 * ViewModel for Medical Sent (Medication Delivery) feature
 */
public class MedicalSentViewModel extends AndroidViewModel {
    private final MedicalSentRepository medicalSentRepository;
    private final MutableLiveData<List<MedicalSent>> medicalSents = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public MedicalSentViewModel(@NonNull Application application) {
        super(application);
        medicalSentRepository = new MedicalSentRepository(application);
    }

    public LiveData<List<MedicalSent>> getMedicalSents() {
        return medicalSents;
    }

    public LiveData<String> getError() {
        return error;
    }

    /**
     * Load all medication delivery requests
     */
    public void loadMedicalSents() {
        medicalSentRepository.getMedicalSentsByGuardian().observeForever(sents -> {
            if (sents != null) {
                medicalSents.setValue(sents);
            } else {
                error.setValue("Không thể tải danh sách yêu cầu gửi thuốc");
            }
        });
    }

    /**
     * Get medication delivery requests by guardian (current user)
     */
    public LiveData<List<MedicalSent>> getMedicalSentsByGuardian() {
        return medicalSentRepository.getMedicalSentsByGuardian();
    }

    /**
     * Create new medication delivery request (simplified)
     */
    public LiveData<Boolean> createMedicalSent(int studentId, String medicineName, String note, Uri imageUri) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        // Simplified version without image for now
        medicalSentRepository.createMedicalSent(null, studentId, "", "", "", "pending", note, "guardian")
            .observeForever(medicalSent -> {
                result.setValue(medicalSent != null);
            });
        return result;
    }

    /**
     * Update medication delivery request (simplified)
     */
    public LiveData<Boolean> updateMedicalSent(int id, int studentId, String medicineName, String note, Uri imageUri) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        // Simplified version without image for now
        medicalSentRepository.updateMedicalSent(id, null, studentId, "", "", "", "pending", note)
            .observeForever(medicalSent -> {
                result.setValue(medicalSent != null);
            });
        return result;
    }

    /**
     * Create new medication delivery request
     */
    public LiveData<MedicalSent> createMedicalSent(MultipartBody.Part prescriptionImage,
                                                     int userId, String guardianPhone,
                                                     String classField, String deliveryTime,
                                                     String status, String notes, String createBy) {
        return medicalSentRepository.createMedicalSent(prescriptionImage, userId, guardianPhone, 
                classField, deliveryTime, status, notes, createBy);
    }

    /**
     * Update medication delivery request
     */
    public LiveData<MedicalSent> updateMedicalSent(int id, MultipartBody.Part prescriptionImage,
                                                     int userId, String guardianPhone,
                                                     String classField, String deliveryTime,
                                                     String status, String notes) {
        return medicalSentRepository.updateMedicalSent(id, prescriptionImage, userId, guardianPhone,
                classField, deliveryTime, status, notes);
    }

    /**
     * Delete medication delivery request
     */
    public LiveData<Boolean> deleteMedicalSent(int id) {
        return medicalSentRepository.deleteMedicalSent(id);
    }
}
