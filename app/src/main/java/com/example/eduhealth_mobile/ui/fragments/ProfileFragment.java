package com.example.eduhealth_mobile.ui.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.FragmentProfileBinding;
import com.example.eduhealth_mobile.models.User;
import com.example.eduhealth_mobile.ui.activities.LoginActivity;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Profile Fragment - User profile and settings with edit mode
 */
public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private GuardianDashboardViewModel viewModel;
    private PreferencesHelper preferencesHelper;
    private boolean isEditMode = false;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferencesHelper = new PreferencesHelper(requireContext());
        viewModel = new ViewModelProvider(requireActivity()).get(GuardianDashboardViewModel.class);

        loadUserProfile();
        setupListeners();
        setEditMode(false);
    }

    private void loadUserProfile() {
        int userId = preferencesHelper.getUserId();
        
        // Load from API
        viewModel.getUserById(userId).observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUser = user;
                displayUserInfo(user);
                
                // Update SharedPreferences
                preferencesHelper.saveUserFullName(user.getFullname());
                preferencesHelper.saveUserEmail(user.getEmail());
                preferencesHelper.saveUserPhone(user.getPhone());
                preferencesHelper.saveUserAddress(user.getAddress());
            } else {
                // Fallback to SharedPreferences
                loadUserFromPreferences();
            }
        });
    }

    private void loadUserFromPreferences() {
        currentUser = new User();
        currentUser.setUserId(preferencesHelper.getUserId());
        currentUser.setFullname(preferencesHelper.getUserFullName());
        currentUser.setEmail(preferencesHelper.getUserEmail());
        currentUser.setPhone(preferencesHelper.getUserPhone());
        currentUser.setAddress(preferencesHelper.getUserAddress());
        displayUserInfo(currentUser);
    }

    private void displayUserInfo(User user) {
        binding.nameEditText.setText(user.getFullname() != null ? user.getFullname() : "");
        binding.emailEditText.setText(user.getEmail() != null ? user.getEmail() : "");
        binding.phoneEditText.setText(user.getPhone() != null ? user.getPhone() : "");
        binding.addressEditText.setText(user.getAddress() != null ? user.getAddress() : "");
        
        // Update header info
        binding.profileNameText.setText(user.getFullname() != null ? user.getFullname() : "Phụ huynh");
        binding.profileEmailText.setText(user.getEmail() != null ? user.getEmail() : "");
    }

    private void setupListeners() {
        // Edit button
        binding.editButton.setOnClickListener(v -> {
            if (isEditMode) {
                saveProfile();
            } else {
                setEditMode(true);
            }
        });

        // Cancel button
        binding.cancelButton.setOnClickListener(v -> {
            setEditMode(false);
            if (currentUser != null) {
                displayUserInfo(currentUser);
            }
        });

        // Change password button
        binding.changePasswordButton.setOnClickListener(v -> showChangePasswordDialog());

        // Logout button
        binding.logoutButton.setOnClickListener(v -> showLogoutDialog());
    }

    private void setEditMode(boolean editMode) {
        isEditMode = editMode;
        
        binding.nameEditText.setEnabled(editMode);
        binding.emailEditText.setEnabled(editMode);
        binding.phoneEditText.setEnabled(editMode);
        binding.addressEditText.setEnabled(editMode);
        
        if (editMode) {
            binding.editButton.setText("Lưu");
            binding.cancelButton.setVisibility(View.VISIBLE);
            binding.nameEditText.requestFocus();
        } else {
            binding.editButton.setText("Chỉnh sửa");
            binding.cancelButton.setVisibility(View.GONE);
        }
    }

    private void saveProfile() {
        String fullname = binding.nameEditText.getText().toString().trim();
        String email = binding.emailEditText.getText().toString().trim();
        String phone = binding.phoneEditText.getText().toString().trim();
        String address = binding.addressEditText.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(fullname)) {
            binding.nameEditText.setError("Tên không được để trống");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            binding.emailEditText.setError("Email không được để trống");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailEditText.setError("Email không hợp lệ");
            return;
        }

        // Create updated user
        User updatedUser = new User();
        updatedUser.setFullname(fullname);
        updatedUser.setEmail(email);
        updatedUser.setPhone(phone);
        updatedUser.setAddress(address);

        // Show loading
        binding.editButton.setEnabled(false);
        binding.editButton.setText("Đang lưu...");

        // Call API
        int userId = preferencesHelper.getUserId();
        viewModel.updateUser(userId, updatedUser).observe(getViewLifecycleOwner(), success -> {
            binding.editButton.setEnabled(true);
            
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(requireContext(), "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();
                currentUser = updatedUser;
                currentUser.setUserId(userId);
                setEditMode(false);
                
                // Update SharedPreferences
                preferencesHelper.saveUserFullName(fullname);
                preferencesHelper.saveUserEmail(email);
                preferencesHelper.saveUserPhone(phone);
                preferencesHelper.saveUserAddress(address);
            } else {
                Toast.makeText(requireContext(), "Cập nhật thất bại. Vui lòng thử lại", Toast.LENGTH_SHORT).show();
                binding.editButton.setText("Lưu");
            }
        });
    }

    private void showChangePasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText currentPasswordEdit = dialogView.findViewById(R.id.currentPasswordEditText);
        EditText newPasswordEdit = dialogView.findViewById(R.id.newPasswordEditText);
        EditText confirmPasswordEdit = dialogView.findViewById(R.id.confirmPasswordEditText);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Đổi mật khẩu")
                .setView(dialogView)
                .setPositiveButton("Đổi mật khẩu", (dialog, which) -> {
                    String currentPassword = currentPasswordEdit.getText().toString().trim();
                    String newPassword = newPasswordEdit.getText().toString().trim();
                    String confirmPassword = confirmPasswordEdit.getText().toString().trim();

                    if (TextUtils.isEmpty(currentPassword)) {
                        Toast.makeText(requireContext(), "Vui lòng nhập mật khẩu hiện tại", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (TextUtils.isEmpty(newPassword)) {
                        Toast.makeText(requireContext(), "Vui lòng nhập mật khẩu mới", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPassword.length() < 6) {
                        Toast.makeText(requireContext(), "Mật khẩu mới phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPassword.equals(confirmPassword)) {
                        Toast.makeText(requireContext(), "Mật khẩu xác nhận không khớp", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    changePassword(currentPassword, newPassword);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void changePassword(String currentPassword, String newPassword) {
        // TODO: Implement change password API call
        // For now, show success message
        Toast.makeText(requireContext(), "Đổi mật khẩu thành công. Vui lòng đăng nhập lại", Toast.LENGTH_LONG).show();
        
        // Auto logout after password change
        new android.os.Handler().postDelayed(() -> {
            preferencesHelper.clearData();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        }, 2000);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_logout_title)
                .setMessage(R.string.confirm_logout_message)
                .setPositiveButton(R.string.action_logout, (dialog, which) -> performLogout())
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void performLogout() {
        viewModel.logout().observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success)) {
                // Clear local data
                preferencesHelper.clearData();
                
                // Navigate to login
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            } else {
                // Even if API fails, still logout locally
                preferencesHelper.clearData();
                
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
