package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.eduhealth_mobile.models.LoginResponse;
import com.example.eduhealth_mobile.repository.AuthRepository;

/**
 * ViewModel for Login screen
 */
public class LoginViewModel extends AndroidViewModel {
    private final AuthRepository authRepository;
    
    public LoginViewModel(@NonNull Application application) {
        super(application);
        authRepository = new AuthRepository(application);
    }
    
    /**
     * Login with email and password
     * Only allows Guardian role (roleId = 4)
     */
    public LiveData<LoginResponse.LoginData> login(String email, String password) {
        return authRepository.login(email, password);
    }
}
