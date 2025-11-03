package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.MedicalEvent;
import com.example.eduhealth_mobile.repositories.MedicalEventRepository;

import java.util.List;

/**
 * ViewModel for Medical Events feature
 */
public class MedicalEventViewModel extends AndroidViewModel {
    private final MedicalEventRepository medicalEventRepository;
    private final MutableLiveData<List<MedicalEvent>> medicalEvents = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public MedicalEventViewModel(@NonNull Application application) {
        super(application);
        medicalEventRepository = new MedicalEventRepository(application);
    }

    public LiveData<List<MedicalEvent>> getMedicalEvents() {
        return medicalEvents;
    }

    public LiveData<String> getError() {
        return error;
    }

    /**
     * Load all medical events by guardian
     */
    public void loadMedicalEvents() {
        medicalEventRepository.getMedicalEventsByGuardian().observeForever(events -> {
            if (events != null) {
                medicalEvents.setValue(events);
            } else {
                error.setValue("Không thể tải danh sách sự kiện");
            }
        });
    }

    /**
     * Load medical events by month
     */
    public void loadMedicalEventsByMonth(int month, int year) {
        // For now, load all and filter on client side
        // In production, add API endpoint for month filter
        medicalEventRepository.getMedicalEventsByGuardian().observeForever(events -> {
            if (events != null) {
                medicalEvents.setValue(events);
            } else {
                error.setValue("Không thể tải danh sách sự kiện");
            }
        });
    }

    /**
     * Get medical events by guardian (current user)
     */
    public LiveData<List<MedicalEvent>> getMedicalEventsByGuardian() {
        return medicalEventRepository.getMedicalEventsByGuardian();
    }
}
