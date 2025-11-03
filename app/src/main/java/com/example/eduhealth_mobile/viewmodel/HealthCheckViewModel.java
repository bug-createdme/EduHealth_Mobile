package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.HealthCheckForm;
import com.example.eduhealth_mobile.models.HealthCheckResult;
import com.example.eduhealth_mobile.repositories.HealthCheckRepository;

import java.util.List;

/**
 * ViewModel for Health Check (Checkup) feature
 */
public class HealthCheckViewModel extends AndroidViewModel {
    private final HealthCheckRepository healthCheckRepository;
    private final MutableLiveData<List<HealthCheckResult>> healthCheckResults = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> confirmSuccess = new MutableLiveData<>();

    public HealthCheckViewModel(@NonNull Application application) {
        super(application);
        healthCheckRepository = new HealthCheckRepository(application);
    }

    public LiveData<List<HealthCheckResult>> getHealthCheckResults() {
        return healthCheckResults;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getConfirmSuccess() {
        return confirmSuccess;
    }

    /**
     * Get health check forms by student ID
     */
    public LiveData<List<HealthCheckForm>> getHealthCheckFormsByStudent(int studentId) {
        return healthCheckRepository.getHealthCheckFormsByStudent(studentId);
    }

    /**
     * Get health check result
     */
    public LiveData<HealthCheckResult> getHealthCheckResult(int hcId, int studentId) {
        return healthCheckRepository.getHealthCheckResult(hcId, studentId);
    }

    /**
     * Load health checks by student ID
     */
    public void loadHealthChecksByStudent(int studentId) {
        healthCheckRepository.getHealthCheckFormsByStudent(studentId).observeForever(forms -> {
            if (forms != null) {
                // For simplicity, we'll convert forms to results
                // In real app, you might need different API endpoint
                healthCheckResults.setValue((List<HealthCheckResult>)(List<?>) forms);
            } else {
                error.setValue("Không thể tải danh sách phiếu khám");
            }
        });
    }

    /**
     * Confirm health check form
     */
    public void confirmHealthCheck(int formId) {
        healthCheckRepository.confirmHealthCheckForm(formId, "approved").observeForever(success -> {
            if (success != null && success) {
                confirmSuccess.setValue(true);
            } else {
                error.setValue("Không thể xác nhận phiếu khám");
            }
        });
    }

    /**
     * Confirm or reject health check form
     * @param formId ID of the form
     * @param status "approved" or "rejected"
     */
    public LiveData<Boolean> confirmHealthCheckForm(int formId, String status) {
        return healthCheckRepository.confirmHealthCheckForm(formId, status);
    }
}
