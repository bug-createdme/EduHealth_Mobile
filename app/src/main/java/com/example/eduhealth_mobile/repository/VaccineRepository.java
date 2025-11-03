package com.example.eduhealth_mobile.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.GuardianVaccineResponse;
import com.example.eduhealth_mobile.network.ApiClient;
import com.example.eduhealth_mobile.network.ApiService;
import com.example.eduhealth_mobile.utils.PreferencesHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for Vaccine operations
 */
public class VaccineRepository {
    private static final String TAG = "VaccineRepository";
    private final ApiService apiService;
    private final PreferencesHelper preferencesHelper;

    public VaccineRepository(Context context) {
        this.apiService = ApiClient.getInstance(context).getApiService();
        this.preferencesHelper = new PreferencesHelper(context);
    }

    /**
     * Get vaccines by guardian
     */
    public LiveData<GuardianVaccineResponse> getVaccinesByGuardian() {
        MutableLiveData<GuardianVaccineResponse> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(null);
            return result;
        }
        
        int userId = preferencesHelper.getUserId();
        apiService.getVaccinesByGuardian(userId, "Bearer " + token)
            .enqueue(new Callback<GuardianVaccineResponse>() {
                @Override
                public void onResponse(Call<GuardianVaccineResponse> call, 
                                     Response<GuardianVaccineResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "Get vaccines successful");
                        result.setValue(response.body());
                    } else {
                        Log.e(TAG, "Get vaccines failed: " + response.code());
                        result.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<GuardianVaccineResponse> call, Throwable t) {
                    Log.e(TAG, "Get vaccines error: " + t.getMessage(), t);
                    result.setValue(null);
                }
            });
        
        return result;
    }

    /**
     * Confirm vaccine (approve or reject)
     * @param vaccineId ID of the vaccine
     * @param approved true to approve, false to reject
     */
    public LiveData<Boolean> confirmVaccine(int vaccineId, boolean approved) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(false);
            return result;
        }
        
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("isConfirmed", approved);
        body.put("vh_id", vaccineId);
        apiService.confirmVaccine(vaccineId, "Bearer " + token, body)
            .enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Confirm vaccine successful: " + (approved ? "Approved" : "Rejected"));
                        result.setValue(true);
                    } else {
                        Log.e(TAG, "Confirm vaccine failed: " + response.code());
                        result.setValue(false);
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Confirm vaccine error: " + t.getMessage(), t);
                    result.setValue(false);
                }
            });
        
        return result;
    }
}
