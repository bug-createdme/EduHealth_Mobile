package com.example.eduhealth_mobile.network;

import android.content.Context;

import com.example.eduhealth_mobile.utils.Constants;
import com.example.eduhealth_mobile.utils.PreferencesHelper;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Auth Interceptor để tự động thêm Authorization header vào mọi request
 */
public class AuthInterceptor implements Interceptor {
    private final PreferencesHelper preferencesHelper;

    public AuthInterceptor(Context context) {
        this.preferencesHelper = new PreferencesHelper(context);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();
        
        // Bỏ qua việc thêm token nếu là login request
        if (originalRequest.url().encodedPath().contains("/auth/login")) {
            return chain.proceed(originalRequest);
        }
        
        // Lấy token từ SharedPreferences
        String token = preferencesHelper.getAccessToken();
        
        // Nếu không có token, tiếp tục request không có auth header
        if (token == null || token.isEmpty()) {
            return chain.proceed(originalRequest);
        }
        
        // Thêm Authorization header với Bearer token
        Request newRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
        
        return chain.proceed(newRequest);
    }
}
