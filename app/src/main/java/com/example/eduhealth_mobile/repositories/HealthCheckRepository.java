package com.example.eduhealth_mobile.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.HealthCheckResult;
import com.example.eduhealth_mobile.models.HealthCheckForm;
import com.example.eduhealth_mobile.network.ApiClient;
import com.example.eduhealth_mobile.network.ApiService;
import com.example.eduhealth_mobile.utils.PreferencesHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthCheckRepository {
    private final ApiService apiService;
    private final PreferencesHelper preferencesHelper;

    public HealthCheckRepository(Context context) {
        this.apiService = ApiClient.getInstance(context).getApiService();
        this.preferencesHelper = new PreferencesHelper(context);
    }

    public LiveData<List<HealthCheckForm>> getHealthCheckFormsByStudent(int studentId) {
        MutableLiveData<List<HealthCheckForm>> liveData = new MutableLiveData<>();
        
        apiService.getHealthCheckFormsByStudent(studentId).enqueue(new Callback<ApiService.HealthCheckResponse>() {
            @Override
            public void onResponse(Call<ApiService.HealthCheckResponse> call, Response<ApiService.HealthCheckResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    liveData.postValue(response.body().data);
                } else {
                    liveData.postValue(null);
                }
            }

            @Override
            public void onFailure(Call<ApiService.HealthCheckResponse> call, Throwable t) {
                liveData.postValue(null);
            }
        });
        
        return liveData;
    }

    public LiveData<HealthCheckResult> getHealthCheckResult(int hcId, int studentId) {
        MutableLiveData<HealthCheckResult> liveData = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            liveData.setValue(null);
            return liveData;
        }
        
        apiService.getHealthCheckResult(hcId, studentId, "Bearer " + token).enqueue(new Callback<HealthCheckResult>() {
            @Override
            public void onResponse(Call<HealthCheckResult> call, Response<HealthCheckResult> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(response.body());
                } else {
                    liveData.postValue(null);
                }
            }

            @Override
            public void onFailure(Call<HealthCheckResult> call, Throwable t) {
                liveData.postValue(null);
            }
        });
        
        return liveData;
    }

    public LiveData<Boolean> confirmHealthCheckForm(int formId, String status) {
        MutableLiveData<Boolean> liveData = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            liveData.setValue(false);
            return liveData;
        }
        
        Map<String, String> body = new HashMap<>();
        body.put("status", status);
        
        apiService.confirmHealthCheckForm(formId, "Bearer " + token, body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                liveData.postValue(response.isSuccessful());
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                liveData.postValue(false);
            }
        });
        
        return liveData;
    }
}
