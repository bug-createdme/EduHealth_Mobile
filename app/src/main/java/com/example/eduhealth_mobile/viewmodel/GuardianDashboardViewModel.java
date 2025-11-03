package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.models.Notification;
import com.example.eduhealth_mobile.models.Student;
import com.example.eduhealth_mobile.models.User;
import com.example.eduhealth_mobile.models.CreateStudentRequest;
import com.example.eduhealth_mobile.models.GuardianVaccineResponse;
import com.example.eduhealth_mobile.network.ApiService;
import com.example.eduhealth_mobile.repository.AuthRepository;
import com.example.eduhealth_mobile.repository.GuardianRepository;
import com.example.eduhealth_mobile.repository.VaccineRepository;

import java.util.List;

/**
 * ViewModel for Guardian Dashboard (Home Fragment)
 */
public class GuardianDashboardViewModel extends AndroidViewModel {
    private final GuardianRepository guardianRepository;
    private final VaccineRepository vaccineRepository;
    private final AuthRepository authRepository;
    private final MutableLiveData<String> error = new MutableLiveData<>();
    
    public GuardianDashboardViewModel(@NonNull Application application) {
        super(application);
        guardianRepository = new GuardianRepository(application);
        vaccineRepository = new VaccineRepository(application);
        authRepository = new AuthRepository(application);
    }

    public LiveData<String> getError() {
        return error;
    }
    
    /**
     * Get students by guardian user ID
     */
        public LiveData<List<Student>> getStudents() {
            return guardianRepository.getStudentsByGuardianUserId();
    }
    
    /**
     * Get medical records by guardian
     */
    public LiveData<List<MedicalRecord>> getMedicalRecords() {
        return guardianRepository.getMedicalRecordsByGuardian();
    }
    
    /**
     * Get vaccine data for guardian
     */
    public LiveData<GuardianVaccineResponse> getVaccines() {
        return vaccineRepository.getVaccinesByGuardian();
    }
    
    /**
     * Get notifications
     */
    public LiveData<List<Notification>> getNotifications() {
        return guardianRepository.getNotifications();
    }

    /**
     * Mark notifications as read
     */
    public LiveData<Boolean> markNotificationsAsRead(java.util.List<Integer> notificationIds) {
        return guardianRepository.markNotificationsAsRead(notificationIds);
    }
    
    /**
     * Get user by ID
     */
    public LiveData<User> getUserById(int userId) {
        return guardianRepository.getUserById(userId);
    }
    
    /**
     * Update user profile
     */
    public LiveData<Boolean> updateUser(int userId, User user) {
        return guardianRepository.updateUser(userId, user);
    }
    
    /**
     * Create student with medical record
     */
    public LiveData<ApiService.CreateStudentResponse> createStudentWithMedicalRecord(CreateStudentRequest request) {
        return guardianRepository.createStudentWithMedicalRecord(request);
    }
    
    /**
     * Update medical record
     */
    public LiveData<Boolean> updateMedicalRecord(int recordId, CreateStudentRequest request) {
        return guardianRepository.updateMedicalRecord(recordId, request);
    }
    
    /**
     * Delete medical record
     */
    public LiveData<Boolean> deleteMedicalRecord(int recordId) {
        return guardianRepository.deleteMedicalRecord(recordId);
    }

    /**
     * Load medical records by guardian
     */
    public void loadMedicalRecords() {
        guardianRepository.getMedicalRecordsByGuardian().observeForever(records -> {
            if (records == null) {
                error.setValue("Không thể tải danh sách con");
            }
        });
    }
    
    /**
     * Logout
     */
    public LiveData<Boolean> logout() {
        return authRepository.logout();
    }
}
