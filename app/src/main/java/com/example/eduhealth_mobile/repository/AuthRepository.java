package com.example.eduhealth_mobile.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.LoginRequest;
import com.example.eduhealth_mobile.models.LoginResponse;
import com.example.eduhealth_mobile.network.ApiClient;
import com.example.eduhealth_mobile.network.ApiService;
import com.example.eduhealth_mobile.utils.Constants;
import com.example.eduhealth_mobile.utils.PreferencesHelper;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for authentication operations
 */
public class AuthRepository {
    private static final String TAG = "AuthRepository";
    private final ApiService apiService;
    private final PreferencesHelper preferencesHelper;

    public AuthRepository(Context context) {
        this.apiService = ApiClient.getInstance(context).getApiService();
        this.preferencesHelper = new PreferencesHelper(context);
    }

    /**
     * Login - chỉ cho phép Guardian (roleId = 4)
     */
    public LiveData<LoginResponse.LoginData> login(String email, String password) {
        MutableLiveData<LoginResponse.LoginData> result = new MutableLiveData<>();
        
        LoginRequest request = new LoginRequest(email, password);
        apiService.login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse.LoginData data = response.body().getData();

                    // Accept Guardian by either roleId == 4 OR role name == "Guardian" (case-insensitive)
                    String roleName = data.getUser().getRole();
                    int roleId = data.getUser().getRoleId();
                    boolean isGuardian = roleId == Constants.ROLE_GUARDIAN
                            || (roleName != null && roleName.equalsIgnoreCase("Guardian"));

                    if (isGuardian) {
                        // Normalize roleId to 4 if backend only returns role name
                        if (roleId != Constants.ROLE_GUARDIAN) {
                            roleId = Constants.ROLE_GUARDIAN;
                        }

                        // Save login data to SharedPreferences
                        preferencesHelper.saveLoginData(
                                data.getAccessToken(),
                                data.getRefreshToken(),
                                data.getUser().getId(),
                                data.getUser().getFullname(),
                                data.getUser().getEmail(),
                                roleId,
                                data.getUser().getFullname(),
                                data.getUser().getPhone() != null ? data.getUser().getPhone() : data.getUser().getPhoneNumber(),
                                data.getUser().getAddress()
                        );

                        Log.d(TAG, "Login successful for Guardian: " + data.getUser().getFullname());
                        result.setValue(data);
                    } else {
                        // Not a Guardian
                        Log.w(TAG, "Login failed: User is not a Guardian. roleId=" + data.getUser().getRoleId() + ", role=" + data.getUser().getRole());
                        result.setValue(null);
                    }
                } else {
                    Log.e(TAG, "Login failed: " + response.code());
                    result.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Log.e(TAG, "Login error: " + t.getMessage(), t);
                result.setValue(null);
            }
        });
        
        return result;
    }

    /**
     * Logout
     */
    public LiveData<Boolean> logout() {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        String refreshToken = preferencesHelper.getRefreshToken();
        if (refreshToken == null || refreshToken.isEmpty()) {
            // No refresh token, just clear local data
            preferencesHelper.clearData();
            result.setValue(true);
            return result;
        }
        
        Map<String, String> body = new HashMap<>();
        body.put("refreshToken", refreshToken);
        
        apiService.logout(body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                // Clear local data regardless of API response
                preferencesHelper.clearData();
                Log.d(TAG, "Logout successful");
                result.setValue(true);
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                // Clear local data even if API call fails
                preferencesHelper.clearData();
                Log.e(TAG, "Logout error: " + t.getMessage(), t);
                result.setValue(true);
            }
        });
        
        return result;
    }

    /**
     * Change password
     */
    public LiveData<Boolean> changePassword(String currentPassword, String newPassword) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(false);
            return result;
        }
        
        Map<String, String> body = new HashMap<>();
        body.put("currentPassword", currentPassword);
        body.put("newPassword", newPassword);
        
        apiService.changePassword("Bearer " + token, body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Change password successful");
                    result.setValue(true);
                } else {
                    Log.e(TAG, "Change password failed: " + response.code());
                    result.setValue(false);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Change password error: " + t.getMessage(), t);
                result.setValue(false);
            }
        });
        
        return result;
    }
}
