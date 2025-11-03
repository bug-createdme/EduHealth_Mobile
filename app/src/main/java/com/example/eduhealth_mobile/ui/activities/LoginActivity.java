package com.example.eduhealth_mobile.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.ActivityLoginBinding;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.LoginViewModel;

/**
 * Login Activity - Only allows Guardian role (roleId = 4)
 */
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

        setupListeners();
    }

    private void setupListeners() {
        binding.loginButton.setOnClickListener(v -> handleLogin());
    }

    private void handleLogin() {
        String email = binding.emailEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString().trim();

        // Validation
        if (email.isEmpty()) {
            binding.emailInputLayout.setError(getString(R.string.error_empty_email));
            return;
        } else {
            binding.emailInputLayout.setError(null);
        }

        if (password.isEmpty()) {
            binding.passwordInputLayout.setError(getString(R.string.error_empty_password));
            return;
        } else {
            binding.passwordInputLayout.setError(null);
        }

        // Show loading
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.loginButton.setEnabled(false);
        binding.errorTextView.setVisibility(View.GONE);

        // Call API
        viewModel.login(email, password).observe(this, loginData -> {
            binding.progressBar.setVisibility(View.GONE);
            binding.loginButton.setEnabled(true);

            if (loginData != null) {
                // Login successful - user is Guardian
                Toast.makeText(this, R.string.success_login, Toast.LENGTH_SHORT).show();
                navigateToDashboard();
            } else {
                // Login failed - either wrong credentials or not Guardian
                binding.errorTextView.setText(R.string.error_guardian_only);
                binding.errorTextView.setVisibility(View.VISIBLE);
                Toast.makeText(this, R.string.error_guardian_only, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(this, GuardianDashboardActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
