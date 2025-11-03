package com.example.eduhealth_mobile.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Helper class để quản lý SharedPreferences
 * Lưu trữ token, user info và role
 */
public class PreferencesHelper {
    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public PreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save login data
        public void saveLoginData(String accessToken, String refreshToken, int userId, 
                                 String userName, String userEmail, int userRole, 
                                 String fullName, String phone, String address) {
        editor.putString(Constants.KEY_ACCESS_TOKEN, accessToken);
        editor.putString(Constants.KEY_REFRESH_TOKEN, refreshToken);
        editor.putInt(Constants.KEY_USER_ID, userId);
        editor.putString(Constants.KEY_USER_NAME, userName);
        editor.putString(Constants.KEY_USER_EMAIL, userEmail);
        editor.putInt(Constants.KEY_USER_ROLE, userRole);
            editor.putString(Constants.KEY_USER_FULL_NAME, fullName);
            editor.putString(Constants.KEY_USER_PHONE, phone);
            editor.putString(Constants.KEY_USER_ADDRESS, address);
        editor.putBoolean(Constants.KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    // Get access token
    public String getAccessToken() {
        return sharedPreferences.getString(Constants.KEY_ACCESS_TOKEN, null);
    }

    // Get refresh token
    public String getRefreshToken() {
        return sharedPreferences.getString(Constants.KEY_REFRESH_TOKEN, null);
    }

    // Get user ID
    public int getUserId() {
        return sharedPreferences.getInt(Constants.KEY_USER_ID, -1);
    }

    // Get user name
    public String getUserName() {
        return sharedPreferences.getString(Constants.KEY_USER_NAME, "");
    }

    // Get user email
    public String getUserEmail() {
        return sharedPreferences.getString(Constants.KEY_USER_EMAIL, "");
    }

        // Get user full name
        public String getUserFullName() {
            return sharedPreferences.getString(Constants.KEY_USER_FULL_NAME, "");
        }

        // Get user phone
        public String getUserPhone() {
            return sharedPreferences.getString(Constants.KEY_USER_PHONE, "");
        }

        // Get user address
        public String getUserAddress() {
            return sharedPreferences.getString(Constants.KEY_USER_ADDRESS, "");
        }

    // Get user role
    public int getUserRole() {
        return sharedPreferences.getInt(Constants.KEY_USER_ROLE, -1);
    }

    // Save/Load guardianObId
    public void saveGuardianObId(int obId) {
        editor.putInt(Constants.KEY_GUARDIAN_OB_ID, obId);
        editor.apply();
    }

    public int getGuardianObId() {
        return sharedPreferences.getInt(Constants.KEY_GUARDIAN_OB_ID, -1);
    }

    // Save individual user fields
    public void saveUserFullName(String fullName) {
        editor.putString(Constants.KEY_USER_FULL_NAME, fullName);
        editor.apply();
    }

    public void saveUserEmail(String email) {
        editor.putString(Constants.KEY_USER_EMAIL, email);
        editor.apply();
    }

    public void saveUserPhone(String phone) {
        editor.putString(Constants.KEY_USER_PHONE, phone);
        editor.apply();
    }

    public void saveUserAddress(String address) {
        editor.putString(Constants.KEY_USER_ADDRESS, address);
        editor.apply();
    }

    // Check if logged in
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(Constants.KEY_IS_LOGGED_IN, false);
    }

    // Check if user is Guardian (roleId = 4)
    public boolean isGuardian() {
        return getUserRole() == Constants.ROLE_GUARDIAN;
    }

    // Clear all data (logout)
    public void clearData() {
        editor.clear();
        editor.apply();
    }
}
