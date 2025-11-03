package com.example.eduhealth_mobile.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.MedicalEvent;
import com.example.eduhealth_mobile.network.ApiClient;
import com.example.eduhealth_mobile.network.ApiService;
import com.example.eduhealth_mobile.utils.PreferencesHelper;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicalEventRepository {
    private final ApiService apiService;
    private final PreferencesHelper preferencesHelper;

    public MedicalEventRepository(Context context) {
        this.apiService = ApiClient.getInstance(context).getApiService();
        this.preferencesHelper = new PreferencesHelper(context);
    }

    public LiveData<List<MedicalEvent>> getMedicalEventsByGuardian() {
        MutableLiveData<List<MedicalEvent>> liveData = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            liveData.setValue(null);
            return liveData;
        }
        
        int userId = preferencesHelper.getUserId();
        
        apiService.getMedicalEventsByGuardian(userId, "Bearer " + token).enqueue(new Callback<List<MedicalEvent>>() {
            @Override
            public void onResponse(Call<List<MedicalEvent>> call, Response<List<MedicalEvent>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(response.body());
                } else {
                    liveData.postValue(null);
                }
            }

            @Override
            public void onFailure(Call<List<MedicalEvent>> call, Throwable t) {
                liveData.postValue(null);
            }
        });
        
        return liveData;
    }
}
