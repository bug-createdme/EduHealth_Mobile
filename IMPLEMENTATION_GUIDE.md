# HƯỚNG DẪN TRIỂN KHAI MOBILE APP EDUHEALTH - GUARDIAN ROLE

## ✅ ĐÃ HOÀN THÀNH

### 1. Cấu hình Dependencies (build.gradle.kts)
- ✅ Thêm Retrofit, Gson, ViewModel, LiveData
- ✅ Thêm RecyclerView, CardView, Material Components  
- ✅ Thêm Glide cho image loading
- ✅ Enable ViewBinding
- ✅ Giảm minSdk từ 36 xuống 26 (tương thích nhiều thiết bị)

### 2. Cấu trúc Package MVVM
```
com.example.eduhealth_mobile/
├── models/          ✅ Đã tạo
├── network/         ✅ Đã tạo
├── repository/      ✅ Đã tạo structure
├── viewmodel/       ✅ Đã tạo structure
├── ui/
│   ├── activities/  ✅ Đã tạo structure
│   ├── fragments/   ✅ Đã tạo structure
│   └── adapters/    ✅ Đã tạo structure
└── utils/           ✅ Đã tạo
```

### 3. Model Classes ✅
- User.java
- LoginRequest.java
- LoginResponse.java
- Student.java
- MedicalRecord.java
- Notification.java
- VaccineHistory.java
- GuardianVaccineResponse.java
- HealthCheckForm.java

### 4. Utils ✅
- Constants.java - API URLs, SharedPref keys, Role IDs
- PreferencesHelper.java - Quản lý token và user session
- DateUtils.java - Format date/time

### 5. Network Layer ✅
- ApiService.java - Định nghĩa tất cả endpoints
- ApiClient.java - Retrofit singleton với logging
- AuthInterceptor.java - Tự động thêm Bearer token

---

## 📋 CẦN TRIỂN KHAI TIẾP

### BƯỚC 1: Tạo Repository Classes

**AuthRepository.java**
```java
package com.example.eduhealth_mobile.repository;

import android.content.Context;
import androidx.lifecycle.MutableLiveData;
import com.example.eduhealth_mobile.models.*;
import com.example.eduhealth_mobile.network.ApiClient;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {
    private final ApiClient apiClient;
    private final PreferencesHelper preferencesHelper;

    public AuthRepository(Context context) {
        this.apiClient = ApiClient.getInstance(context);
        this.preferencesHelper = new PreferencesHelper(context);
    }

    public MutableLiveData<LoginResponse.LoginData> login(String email, String password) {
        MutableLiveData<LoginResponse.LoginData> result = new MutableLiveData<>();
        
        LoginRequest request = new LoginRequest(email, password);
        apiClient.getApiService().login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse.LoginData data = response.body().getData();
                    
                    // Chỉ cho phép Guardian login (roleId = 4)
                    if (data.getUser().getRoleId() == 4) {
                        // Lưu token và user info
                        preferencesHelper.saveLoginData(
                            data.getAccessToken(),
                            data.getRefreshToken(),
                            data.getUser().getId(),
                            data.getUser().getFullname(),
                            data.getUser().getEmail(),
                            data.getUser().getRoleId()
                        );
                        result.setValue(data);
                    } else {
                        result.setValue(null); // Không phải Guardian
                    }
                } else {
                    result.setValue(null);
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                result.setValue(null);
            }
        });
        
        return result;
    }

    public void logout() {
        preferencesHelper.clearData();
    }
}
```

**GuardianRepository.java** - Tương tự, gọi API getMedicalRecordsByGuardian, getStudentsByGuardianUserId

**VaccineRepository.java** - Gọi API getVaccinesByGuardian, confirmVaccine

### BƯỚC 2: Tạo ViewModel Classes

**LoginViewModel.java**
```java
package com.example.eduhealth_mobile.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.eduhealth_mobile.models.LoginResponse;
import com.example.eduhealth_mobile.repository.AuthRepository;

public class LoginViewModel extends AndroidViewModel {
    private final AuthRepository repository;
    
    public LoginViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthRepository(application);
    }
    
    public LiveData<LoginResponse.LoginData> login(String email, String password) {
        return repository.login(email, password);
    }
}
```

### BƯỚC 3: Tạo XML Resources

**res/values/colors.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="primary">#2563EB</color>
    <color name="primary_dark">#1D4ED8</color>
    <color name="accent">#06B6D4</color>
    <color name="background">#F5F5F5</color>
    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
    <color name="text_primary">#1E293B</color>
    <color name="text_secondary">#64748B</color>
    <color name="success">#10B981</color>
    <color name="warning">#F59E0B</color>
    <color name="error">#EF4444</color>
</resources>
```

**res/values/strings.xml**
```xml
<resources>
    <string name="app_name">EduHealth Guardian</string>
    <string name="login_title">Đăng nhập</string>
    <string name="email_hint">Email</string>
    <string name="password_hint">Mật khẩu</string>
    <string name="login_button">Đăng nhập</string>
    <string name="dashboard_title">Trang chủ</string>
    <string name="children_title">Con em</string>
    <string name="vaccine_title">Tiêm chủng</string>
    <string name="profile_title">Hồ sơ</string>
    <string name="error_guardian_only">Chỉ phụ huynh mới được đăng nhập</string>
</resources>
```

### BƯỚC 4: Tạo Layouts

**res/layout/activity_login.xml**
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="24dp"
    android:gravity="center">

    <TextView
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="@string/login_title"
        android:textSize="32sp"
        android:textStyle="bold"
        android:textColor="@color/primary"
        android:layout_marginBottom="48dp"/>

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginBottom="16dp">
        
        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/emailEditText"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="@string/email_hint"
            android:inputType="textEmailAddress"/>
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.textfield.TextInputLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginBottom="24dp">
        
        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/passwordEditText"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="@string/password_hint"
            android:inputType="textPassword"/>
    </com.google.android.material.textfield.TextInputLayout>

    <com.google.android.material.button.MaterialButton
        android:id="@+id/loginButton"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="@string/login_button"
        android:textSize="16sp"
        android:paddingVertical="16dp"/>

    <ProgressBar
        android:id="@+id/progressBar"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="16dp"
        android:visibility="gone"/>

</LinearLayout>
```

### BƯỚC 5: Tạo LoginActivity

**ui/activities/LoginActivity.java**
```java
package com.example.eduhealth_mobile.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.eduhealth_mobile.databinding.ActivityLoginBinding;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.LoginViewModel;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private LoginViewModel viewModel;
    private PreferencesHelper preferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferencesHelper = new PreferencesHelper(this);
        
        // Check if already logged in as Guardian
        if (preferencesHelper.isLoggedIn() && preferencesHelper.isGuardian()) {
            navigateToDashboard();
            return;
        }

        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        binding.loginButton.setOnClickListener(v -> handleLogin());
    }

    private void handleLogin() {
        String email = binding.emailEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email và mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.loginButton.setEnabled(false);

        viewModel.login(email, password).observe(this, loginData -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.loginButton.setEnabled(true);

            if (loginData != null) {
                Toast.makeText(this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
                navigateToDashboard();
            } else {
                Toast.makeText(this, "Chỉ phụ huynh được phép đăng nhập", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(this, GuardianDashboardActivity.class);
        startActivity(intent);
        finish();
    }
}
```

### BƯỚC 6: Cập nhật AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Permissions -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.EduHealth_Mobile"
        android:usesCleartextTraffic="true"
        tools:targetApi="31">
        
        <!-- Login Activity - Launcher -->
        <activity
            android:name=".ui.activities.LoginActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Guardian Dashboard Activity -->
        <activity
            android:name=".ui.activities.GuardianDashboardActivity"
            android:exported="false" />

    </application>

</manifest>
```

---

## 🔨 CÁC BƯỚC TIẾP THEO

### 1. GuardianDashboardActivity
- Sử dụng BottomNavigationView với 3 tabs: Dashboard, Children, Vaccine, Profile
- ViewPager2 để chứa các Fragment

### 2. HomeFragment
- Hiển thị tổng quan: số con, số vaccine đã tiêm, chờ xác nhận
- RecyclerView hiển thị notifications

### 3. ChildrenFragment  
- RecyclerView hiển thị danh sách con
- CardView cho mỗi con với thông tin: tên, lớp, chiều cao, cân nặng
- Click vào xem chi tiết health records

### 4. VaccineFragment
- RecyclerView hiển thị danh sách vaccine của các con
- Filter theo status: Đã tiêm, Chờ xác nhận, Không tiêm
- Click vaccine "Chờ xác nhận" → Dialog cho phép/từ chối

### 5. ProfileFragment
- Hiển thị thông tin Guardian
- Button đổi mật khẩu
- Button logout

---

## 🧪 TESTING

### Build & Run
```bash
# Trong terminal PowerShell
cd "c:\Subject Ky 8\PRM392\EduHealth_Mobile"
.\gradlew assembleDebug
```

### Test Flow
1. Launch app → Login screen
2. Login với Guardian credentials
3. Kiểm tra role → Nếu không phải Guardian, hiển thị lỗi
4. Dashboard hiển thị tổng quan
5. Tab Children → Xem danh sách con
6. Tab Vaccine → Xác nhận/từ chối vaccine
7. Tab Profile → Logout

---

## 📱 UI/UX Guidelines

- Sử dụng Material Design Components
- Padding: 16dp cho container, 8dp cho items
- Text sizes: Title 20sp, Body 14sp, Caption 12sp  
- Colors: Primary #2563EB, Success #10B981, Warning #F59E0B
- Loading states với ProgressBar
- Empty states với icon + text
- Error states với Snackbar/Toast

---

## 🔐 AUTHENTICATION FLOW

1. User nhập email/password
2. App gọi API `/auth/login`
3. Nhận response với accessToken, refreshToken, user
4. **Check roleId === 4 (Guardian)**
5. Nếu đúng: Lưu vào SharedPreferences
6. Nếu sai: Hiển thị lỗi "Chỉ phụ huynh được phép đăng nhập"
7. Navigate to Dashboard

---

## 📝 NOTES

- **API Base URL**: https://swp391-be-production-b577.up.railway.app/api/v1/
- **Role Guardian**: roleId = 4
- **Token**: Tự động thêm vào header bởi AuthInterceptor
- **Logging**: Tất cả request/response được log với tag "ApiClient"
- **Date Format**: API dùng "yyyy-MM-dd", Display dùng "dd/MM/yyyy"

---

## ✅ CHECKLIST HOÀN THÀNH

- [x] Dependencies & build.gradle
- [x] Package structure  
- [x] Model classes
- [x] Utils (Constants, PreferencesHelper, DateUtils)
- [x] Network layer (ApiService, ApiClient, AuthInterceptor)
- [ ] Repository classes
- [ ] ViewModel classes
- [ ] Resources (colors, strings, dimens)
- [ ] Layouts (Login, Dashboard, Fragments, Items)
- [ ] Activities & Fragments
- [ ] Adapters
- [ ] AndroidManifest config
- [ ] Testing

---

Sau khi hoàn thành các bước trên, bạn sẽ có một mobile app hoàn chỉnh cho Guardian với đầy đủ chức năng như FE web!
