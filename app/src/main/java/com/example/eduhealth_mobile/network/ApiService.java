package com.example.eduhealth_mobile.network;

import com.example.eduhealth_mobile.models.*;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.*;

/**
 * API Service interface - định nghĩa tất cả endpoints
 * Tương ứng với các API mà FE web đã sử dụng
 */
public interface ApiService {

        // Base URL is configured in Retrofit via ApiClient (Constants.BASE_URL)
        // Keeping this constant for reference only
        String BASE_URL = "http://10.0.2.2:3333/api/v1/";

    // ==================== AUTH APIS ====================
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/logout")
    Call<Void> logout(@Body Map<String, String> body);

    @POST("auth/change-password")
    Call<Void> changePassword(
            @Header("Authorization") String token,
            @Body Map<String, String> body
    );

    // ==================== GUARDIAN APIS ====================
    @GET("guardians/{userId}/students")
    Call<StudentsResponse> getStudentsByGuardianUserId(
            @Path("userId") int userId,
            @Header("Authorization") String token
    );

    // ==================== MEDICAL RECORD APIS ====================
    @GET("medical-records/by-guardian")
    Call<List<MedicalRecord>> getMedicalRecordsByGuardian(
            @Header("Authorization") String token
    );

    @POST("medical-records/student")
    Call<CreateStudentResponse> createStudentWithMedicalRecord(
            @Body CreateStudentRequest request,
            @Header("Authorization") String token
    );

    @PUT("medical-records/student/{id}")
    Call<Void> updateMedicalRecord(
            @Path("id") int id,
            @Body CreateStudentRequest request,
            @Header("Authorization") String token
    );

    @DELETE("medical-records/{id}")
    Call<Void> deleteMedicalRecord(
            @Path("id") int id,
            @Header("Authorization") String token
    );

    // ==================== HEALTH CHECK APIS ====================
    @GET("health-check/student/{studentId}")
    Call<HealthCheckResponse> getHealthCheckFormsByStudent(
            @Path("studentId") int studentId
    );

    @GET("health-check/{hcId}/form-result")
    Call<HealthCheckResult> getHealthCheckResult(
            @Path("hcId") int hcId,
            @Query("student_id") int studentId,
            @Header("Authorization") String token
    );

    @PATCH("health-check/form/{formId}/confirm")
    Call<Void> confirmHealthCheckForm(
            @Path("formId") int formId,
            @Header("Authorization") String token,
            @Body Map<String, String> body
    );

    // ==================== VACCINE APIS ====================
    @GET("vaccine/guardian/{userId}")
    Call<GuardianVaccineResponse> getVaccinesByGuardian(
            @Path("userId") int userId,
            @Header("Authorization") String token
    );

    @GET("vaccine/medical-record/{medicalRecordId}")
    Call<VaccineHistoryByMedicalRecordResponse> getVaccineHistoryByMedicalRecordId(
            @Path("medicalRecordId") int medicalRecordId,
            @Header("Authorization") String token
    );

    @PUT("vaccine/{vaccineId}/confirm")
    Call<Void> confirmVaccine(
            @Path("vaccineId") int vaccineId,
            @Header("Authorization") String token,
            @Body Map<String, Object> body
    );

    // ==================== NOTIFICATION APIS ====================
    @GET("notify/user/{userId}")
    Call<NotificationResponse> getNotificationsForCurrentUser(
            @Path("userId") int userId,
            @Header("Authorization") String token,
            @Query("page") int page,
            @Query("limit") int limit
    );

    @PUT("notify/mark-read")
    Call<Void> markNotificationsAsRead(
            @Header("Authorization") String token,
            @Body Map<String, Object> body
    );

    // ==================== USER APIS ====================
    @GET("users/{id}")
    Call<User> getUserById(
            @Path("id") int id,
            @Header("Authorization") String token
    );

    @PUT("users/edit/{id}")
    Call<User> updateUser(
            @Path("id") int id,
            @Header("Authorization") String token,
            @Body Map<String, String> body
    );

    // ==================== MEDICAL EVENT APIS ====================
    @GET("medical-events/guardian/{userId}")
    Call<List<MedicalEvent>> getMedicalEventsByGuardian(
            @Path("userId") int userId,
            @Header("Authorization") String token
    );

    // ==================== MEDICAL SENT APIS ====================
    @GET("medical-sents/by-guardian")
    Call<List<MedicalSent>> getMedicalSentsByGuardian(
            @Header("Authorization") String token
    );

    @POST("medical-sents")
    @Multipart
    Call<MedicalSent> createMedicalSent(
            @Part MultipartBody.Part prescriptionImage,
            @Part("userId") RequestBody userId,
            @Part("guardianPhone") RequestBody guardianPhone,
            @Part("Class") RequestBody classField,
            @Part("deliveryTime") RequestBody deliveryTime,
            @Part("status") RequestBody status,
            @Part("notes") RequestBody notes,
            @Part("create_by") RequestBody createBy,
            @Header("Authorization") String token
    );

    @PUT("medical-sents/{id}")
    @Multipart
    Call<MedicalSent> updateMedicalSent(
            @Path("id") int id,
            @Part MultipartBody.Part prescriptionImage,
            @Part("userId") RequestBody userId,
            @Part("guardianPhone") RequestBody guardianPhone,
            @Part("Class") RequestBody classField,
            @Part("Delivery_time") RequestBody deliveryTime,
            @Part("status") RequestBody status,
            @Part("notes") RequestBody notes,
            @Header("Authorization") String token
    );

    @DELETE("medical-sents/{id}")
    Call<Void> deleteMedicalSent(
            @Path("id") int id,
            @Header("Authorization") String token
    );

    // Response wrapper classes (giữ nguyên)
    class StudentsResponse {
        public int guardianObId;
        public List<Student> students;
    }

    class HealthCheckResponse {
        public boolean success;
        public List<HealthCheckForm> data;
    }

    class NotificationResponse {
        public List<Notification> notifications;
        public Pagination pagination;
        public int unreadCount;
    }

    class Pagination {
        public int currentPage;
        public int pageSize;
        public int totalItems;
        public int totalPages;
    }

    class VaccineHistoryByMedicalRecordResponse {
        public List<VaccineHistory> vaccineHistory;
    }

    class CreateStudentResponse {
        public String message;
        public StudentData data;
    }

    class StudentData {
        public User student;
        public MedicalRecord medicalRecord;
    }
}