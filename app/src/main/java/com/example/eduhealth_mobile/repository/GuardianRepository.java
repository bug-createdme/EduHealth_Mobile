package com.example.eduhealth_mobile.repository;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.models.Notification;
import com.example.eduhealth_mobile.models.Student;
import com.example.eduhealth_mobile.models.User;
import com.example.eduhealth_mobile.network.ApiClient;
import com.example.eduhealth_mobile.network.ApiService;
import com.example.eduhealth_mobile.utils.PreferencesHelper;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for Guardian-related operations
 */
public class GuardianRepository {
    private static final String TAG = "GuardianRepository";
    private final ApiService apiService;
    private final PreferencesHelper preferencesHelper;

    public GuardianRepository(Context context) {
        this.apiService = ApiClient.getInstance(context).getApiService();
        this.preferencesHelper = new PreferencesHelper(context);
    }

    /**
     * Get students by guardian user ID
     */
    public LiveData<List<Student>> getStudentsByGuardianUserId(int userId) {
        MutableLiveData<List<Student>> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(null);
            return result;
        }
        
        apiService.getStudentsByGuardianUserId(userId, "Bearer " + token)
            .enqueue(new Callback<ApiService.StudentsResponse>() {
                @Override
                public void onResponse(Call<ApiService.StudentsResponse> call, 
                                     Response<ApiService.StudentsResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "Get students successful");
                        // Save guardianObId for later operations
                        try {
                            preferencesHelper.saveGuardianObId(response.body().guardianObId);
                        } catch (Exception ignored) {}
                        result.setValue(response.body().students);
                    } else {
                        Log.e(TAG, "Get students failed: " + response.code());
                        result.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<ApiService.StudentsResponse> call, Throwable t) {
                    Log.e(TAG, "Get students error: " + t.getMessage(), t);
                    result.setValue(null);
                }
            });
        
        return result;
    }

    /**
     * Get students for current logged-in guardian
     */
    public LiveData<List<Student>> getStudentsByGuardianUserId() {
        int userId = preferencesHelper.getUserId();
        return getStudentsByGuardianUserId(userId);
    }

    /**
     * Get medical records by guardian
     */
    public LiveData<List<MedicalRecord>> getMedicalRecordsByGuardian() {
        MutableLiveData<List<MedicalRecord>> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(null);
            return result;
        }
        
        apiService.getMedicalRecordsByGuardian("Bearer " + token)
            .enqueue(new Callback<List<MedicalRecord>>() {
                @Override
                public void onResponse(Call<List<MedicalRecord>> call, 
                                     Response<List<MedicalRecord>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "Get medical records successful: " + response.body().size() + " records");
                        result.setValue(response.body());
                    } else {
                        Log.e(TAG, "Get medical records failed: " + response.code());
                        result.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<List<MedicalRecord>> call, Throwable t) {
                    Log.e(TAG, "Get medical records error: " + t.getMessage(), t);
                    result.setValue(null);
                }
            });
        
        return result;
    }

    /**
     * Get notifications for current user
     */
    public LiveData<List<Notification>> getNotifications() {
        MutableLiveData<List<Notification>> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(null);
            return result;
        }
        
        int userId = preferencesHelper.getUserId();
        apiService.getNotificationsForCurrentUser(userId, "Bearer " + token, 1, 10)
            .enqueue(new Callback<ApiService.NotificationResponse>() {
                @Override
                public void onResponse(Call<ApiService.NotificationResponse> call, 
                                     Response<ApiService.NotificationResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "Get notifications successful");
                        result.setValue(response.body().notifications);
                    } else {
                        Log.e(TAG, "Get notifications failed: " + response.code());
                        result.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<ApiService.NotificationResponse> call, Throwable t) {
                    Log.e(TAG, "Get notifications error: " + t.getMessage(), t);
                    result.setValue(null);
                }
            });
        
        return result;
    }

    /**
     * Mark notifications as read
     */
    public LiveData<Boolean> markNotificationsAsRead(java.util.List<Integer> notificationIds) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(false);
            return result;
        }

        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("notificationIds", notificationIds);

        apiService.markNotificationsAsRead("Bearer " + token, body)
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Log.d(TAG, "Mark notifications as read successful");
                            result.setValue(true);
                        } else {
                            Log.e(TAG, "Mark notifications as read failed: " + response.code());
                            result.setValue(false);
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Log.e(TAG, "Mark notifications as read error: " + t.getMessage(), t);
                        result.setValue(false);
                    }
                });

        return result;
    }

    /**
     * Get user by ID
     */
    public LiveData<User> getUserById(int userId) {
        MutableLiveData<User> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(null);
            return result;
        }
        
        apiService.getUserById(userId, "Bearer " + token)
            .enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "Get user successful");
                        result.setValue(response.body());
                    } else {
                        Log.e(TAG, "Get user failed: " + response.code());
                        result.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    Log.e(TAG, "Get user error: " + t.getMessage(), t);
                    result.setValue(null);
                }
            });
        
        return result;
    }

    /**
     * Update user profile
     */
    public LiveData<Boolean> updateUser(int userId, User user) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(false);
            return result;
        }
        
        // Convert User to Map<String, String>
        java.util.Map<String, String> body = new java.util.HashMap<>();
        if (user.getFullname() != null) body.put("fullname", user.getFullname());
        if (user.getEmail() != null) body.put("email", user.getEmail());
        if (user.getPhone() != null) body.put("phone", user.getPhone());
        if (user.getAddress() != null) body.put("address", user.getAddress());
        
        apiService.updateUser(userId, "Bearer " + token, body)
            .enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> call, Response<User> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Update user successful");
                        result.setValue(true);
                    } else {
                        Log.e(TAG, "Update user failed: " + response.code());
                        result.setValue(false);
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {
                    Log.e(TAG, "Update user error: " + t.getMessage(), t);
                    result.setValue(false);
                }
            });
        
        return result;
    }

    /**
     * Create student with medical record
     */
    public LiveData<ApiService.CreateStudentResponse> createStudentWithMedicalRecord(
            com.example.eduhealth_mobile.models.CreateStudentRequest request) {
        MutableLiveData<ApiService.CreateStudentResponse> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(null);
            return result;
        }
        
        apiService.createStudentWithMedicalRecord(request, "Bearer " + token)
            .enqueue(new Callback<ApiService.CreateStudentResponse>() {
                @Override
                public void onResponse(Call<ApiService.CreateStudentResponse> call, 
                                     Response<ApiService.CreateStudentResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d(TAG, "Create student successful");
                        result.setValue(response.body());
                    } else {
                        Log.e(TAG, "Create student failed: " + response.code());
                        result.setValue(null);
                    }
                }

                @Override
                public void onFailure(Call<ApiService.CreateStudentResponse> call, Throwable t) {
                    Log.e(TAG, "Create student error: " + t.getMessage(), t);
                    result.setValue(null);
                }
            });
        
        return result;
    }

    /**
     * Update medical record
     */
    public LiveData<Boolean> updateMedicalRecord(int recordId, com.example.eduhealth_mobile.models.CreateStudentRequest request) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(false);
            return result;
        }
        
        apiService.updateMedicalRecord(recordId, request, "Bearer " + token)
            .enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Update medical record successful");
                        result.setValue(true);
                    } else {
                        Log.e(TAG, "Update medical record failed: " + response.code());
                        result.setValue(false);
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Update medical record error: " + t.getMessage(), t);
                    result.setValue(false);
                }
            });
        
        return result;
    }

    /**
     * Delete medical record
     */
    public LiveData<Boolean> deleteMedicalRecord(int recordId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();
        
        String token = preferencesHelper.getAccessToken();
        if (token == null || token.isEmpty()) {
            result.setValue(false);
            return result;
        }
        
        apiService.deleteMedicalRecord(recordId, "Bearer " + token)
            .enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Delete medical record successful");
                        result.setValue(true);
                    } else {
                        Log.e(TAG, "Delete medical record failed: " + response.code());
                        result.setValue(false);
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Log.e(TAG, "Delete medical record error: " + t.getMessage(), t);
                    result.setValue(false);
                }
            });
        
        return result;
    }
}
