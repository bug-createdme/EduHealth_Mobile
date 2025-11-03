package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.repository.GuardianRepository;

import java.util.List;

/**
 * ViewModel for Children Fragment
 */
public class ChildrenViewModel extends AndroidViewModel {
    private final GuardianRepository guardianRepository;
    
    public ChildrenViewModel(@NonNull Application application) {
        super(application);
        guardianRepository = new GuardianRepository(application);
    }
    
    /**
     * Get medical records (children list)
     */
    public LiveData<List<MedicalRecord>> getMedicalRecords() {
        return guardianRepository.getMedicalRecordsByGuardian();
    }
}
