package com.example.eduhealth_mobile.repositories;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.MedicalSent;
import com.example.eduhealth_mobile.network.ApiClient;
import com.example.eduhealth_mobile.network.ApiService;
import com.example.eduhealth_mobile.utils.PreferencesHelper;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicalSentRepository {
    private final ApiService apiService;
    private final PreferencesHelper preferencesHelper;

    public MedicalSentRepository(Context context) {
        this.apiService = ApiClient.getInstance(context).getApiService();
        this.preferencesHelper = new PreferencesHelper(context);
    }

    public LiveData<List<MedicalSent>> getMedicalSentsByGuardian() {
        MutableLiveData<List<MedicalSent>> liveData = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            liveData.setValue(null);
            return liveData;
        }
        
        apiService.getMedicalSentsByGuardian("Bearer " + token).enqueue(new Callback<List<MedicalSent>>() {
            @Override
            public void onResponse(Call<List<MedicalSent>> call, Response<List<MedicalSent>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    liveData.postValue(response.body());
                } else {
                    liveData.postValue(null);
                }
            }

            @Override
            public void onFailure(Call<List<MedicalSent>> call, Throwable t) {
                liveData.postValue(null);
            }
        });
        
        return liveData;
    }

    public LiveData<MedicalSent> createMedicalSent(MultipartBody.Part prescriptionImage,
                                                     int userId, String guardianPhone,
                                                     String classField, String deliveryTime,
                                                     String status, String notes, String createBy) {
        MutableLiveData<MedicalSent> liveData = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            liveData.setValue(null);
            return liveData;
        }
        
        RequestBody userIdBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), String.valueOf(userId));
        RequestBody phoneBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), guardianPhone);
        RequestBody classBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), classField);
        RequestBody timeBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), deliveryTime);
        RequestBody statusBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), status);
        RequestBody notesBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), notes != null ? notes : "");
        RequestBody createByBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), createBy);
        
        apiService.createMedicalSent(prescriptionImage, userIdBody, phoneBody, classBody, timeBody, 
                statusBody, notesBody, createByBody, "Bearer " + token)
            .enqueue(new Callback<MedicalSent>() {
                @Override
                public void onResponse(Call<MedicalSent> call, Response<MedicalSent> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        liveData.postValue(response.body());
                    } else {
                        liveData.postValue(null);
                    }
                }

                @Override
                public void onFailure(Call<MedicalSent> call, Throwable t) {
                    liveData.postValue(null);
                }
            });
        
        return liveData;
    }

    public LiveData<MedicalSent> updateMedicalSent(int id, MultipartBody.Part prescriptionImage,
                                                     int userId, String guardianPhone,
                                                     String classField, String deliveryTime,
                                                     String status, String notes) {
        MutableLiveData<MedicalSent> liveData = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            liveData.setValue(null);
            return liveData;
        }
        
        RequestBody userIdBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), String.valueOf(userId));
        RequestBody phoneBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), guardianPhone);
        RequestBody classBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), classField);
        RequestBody timeBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), deliveryTime);
        RequestBody statusBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), status);
        RequestBody notesBody = RequestBody.create(okhttp3.MediaType.parse("text/plain"), notes != null ? notes : "");
        
        apiService.updateMedicalSent(id, prescriptionImage, userIdBody, phoneBody, classBody, 
                timeBody, statusBody, notesBody, "Bearer " + token)
            .enqueue(new Callback<MedicalSent>() {
                @Override
                public void onResponse(Call<MedicalSent> call, Response<MedicalSent> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        liveData.postValue(response.body());
                    } else {
                        liveData.postValue(null);
                    }
                }

                @Override
                public void onFailure(Call<MedicalSent> call, Throwable t) {
                    liveData.postValue(null);
                }
            });
        
        return liveData;
    }

    public LiveData<Boolean> deleteMedicalSent(int id) {
        MutableLiveData<Boolean> liveData = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            liveData.setValue(false);
            return liveData;
        }
        
        apiService.deleteMedicalSent(id, "Bearer " + token).enqueue(new Callback<Void>() {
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
