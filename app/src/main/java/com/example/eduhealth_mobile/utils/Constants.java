package com.example.eduhealth_mobile.utils;

public class Constants {
    // API Base URL
    // Note: On Android emulator, use 10.0.2.2 to reach your host machine's localhost.
    // Ensure the URL ends with a trailing slash per Retrofit requirements.
    public static final String BASE_URL = "http://10.0.2.2:3333/api/v1/";
    
    // SharedPreferences Keys
    public static final String PREF_NAME = "EduHealthPrefs";
    public static final String KEY_ACCESS_TOKEN = "access_token";
    public static final String KEY_REFRESH_TOKEN = "refresh_token";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_ROLE = "user_role";
        public static final String KEY_USER_FULL_NAME = "user_full_name";
        public static final String KEY_USER_PHONE = "user_phone";
        public static final String KEY_USER_ADDRESS = "user_address";
        public static final String KEY_GUARDIAN_OB_ID = "guardian_ob_id";
    public static final String KEY_IS_LOGGED_IN = "is_logged_in";
    
    // Role IDs - giống FE
    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_NURSE = 2;
    public static final int ROLE_STUDENT = 3;
    public static final int ROLE_GUARDIAN = 4;
    
    // Vaccine Status
    public static final String VACCINE_STATUS_PENDING = "Chờ xác nhận";
        public static final String VACCINE_STATUS_CONFIRMED = "Đã xác nhận";
        public static final String VACCINE_STATUS_REJECTED = "Đã từ chối";
        public static final String VACCINE_STATUS_COMPLETED = "Hoàn thành";
    
    // Health Check Status
    public static final String HEALTH_STATUS_NORMAL = "normal";
    public static final String HEALTH_STATUS_FOLLOW_UP = "follow-up";
    public static final String HEALTH_STATUS_ABNORMAL = "abnormal";
    
    // Request Codes
    public static final int REQUEST_CODE_LOGIN = 1001;
    
    // Date Formats
    public static final String DATE_FORMAT_API = "yyyy-MM-dd";
    public static final String DATE_FORMAT_DISPLAY = "dd/MM/yyyy";
    public static final String DATETIME_FORMAT_DISPLAY = "dd/MM/yyyy HH:mm";
}
