package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.eduhealth_mobile.models.GuardianVaccineResponse;
import com.example.eduhealth_mobile.repository.VaccineRepository;

/**
 * ViewModel for Vaccine Fragment
 */
public class VaccineViewModel extends AndroidViewModel {
    private final VaccineRepository vaccineRepository;
    
    public VaccineViewModel(@NonNull Application application) {
        super(application);
        vaccineRepository = new VaccineRepository(application);
    }
    
    /**
     * Get vaccine data for guardian
     */
    public LiveData<GuardianVaccineResponse> getVaccines() {
        return vaccineRepository.getVaccinesByGuardian();
    }
    
    /**
     * Confirm vaccine (approve or reject)
     */
    public LiveData<Boolean> confirmVaccine(int vaccineId, boolean approved) {
        return vaccineRepository.confirmVaccine(vaccineId, approved);
    }
}
