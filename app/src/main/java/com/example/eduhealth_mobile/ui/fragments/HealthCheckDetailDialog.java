package com.example.eduhealth_mobile.ui.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.models.HealthCheckResult;
import com.example.eduhealth_mobile.viewmodel.HealthCheckViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HealthCheckDetailDialog extends DialogFragment {
    private static final String ARG_HEALTH_CHECK = "health_check";

    private HealthCheckViewModel viewModel;
    private HealthCheckResult healthCheck;

    public static HealthCheckDetailDialog newInstance(HealthCheckResult healthCheck) {
        HealthCheckDetailDialog fragment = new HealthCheckDetailDialog();
        Bundle args = new Bundle();
        args.putString(ARG_HEALTH_CHECK, new Gson().toJson(healthCheck));
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_health_check_detail, null);

        if (getArguments() != null) {
            String json = getArguments().getString(ARG_HEALTH_CHECK);
            healthCheck = new Gson().fromJson(json, HealthCheckResult.class);
        }

        setupViews(view);
        setupViewModel();

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(view);
        return builder.create();
    }

    private void setupViews(View view) {
        TextView tvDate = view.findViewById(R.id.tvDate);
        TextView tvHeight = view.findViewById(R.id.tvHeight);
        TextView tvWeight = view.findViewById(R.id.tvWeight);
        TextView tvBloodPressure = view.findViewById(R.id.tvBloodPressure);
        TextView tvVision = view.findViewById(R.id.tvVision);
        TextView tvDentalStatus = view.findViewById(R.id.tvDentalStatus);
        TextView tvEntStatus = view.findViewById(R.id.tvEntStatus);
        TextView tvSkinStatus = view.findViewById(R.id.tvSkinStatus);
        TextView tvGeneralConclusion = view.findViewById(R.id.tvGeneralConclusion);
        MaterialButton btnCancel = view.findViewById(R.id.btnCancel);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirm);

        if (healthCheck != null) {
            // Format date
            String date = healthCheck.getCreatedAt();
            if (date != null && date.length() >= 10) {
                date = date.substring(0, 10);
                try {
                    SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    Date dateObj = inputFormat.parse(date);
                    if (dateObj != null) {
                        date = outputFormat.format(dateObj);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            tvDate.setText(date != null ? date : "N/A");

            tvHeight.setText(String.format(Locale.getDefault(), "%.1f cm", healthCheck.getHeight()));
            tvWeight.setText(String.format(Locale.getDefault(), "%.1f kg", healthCheck.getWeight()));
            tvBloodPressure.setText(healthCheck.getBloodPressure() != null ? healthCheck.getBloodPressure() : "N/A");
            tvVision.setText(String.format(Locale.getDefault(), "Trái: %.1f/10, Phải: %.1f/10",
                    healthCheck.getVisionLeft(), healthCheck.getVisionRight()));
            tvDentalStatus.setText(healthCheck.getDentalStatus() != null ? healthCheck.getDentalStatus() : "N/A");
            tvEntStatus.setText(healthCheck.getEntStatus() != null ? healthCheck.getEntStatus() : "N/A");
            tvSkinStatus.setText(healthCheck.getSkinStatus() != null ? healthCheck.getSkinStatus() : "N/A");
            tvGeneralConclusion.setText(healthCheck.getGeneralConclusion() != null ? healthCheck.getGeneralConclusion() : "N/A");

            // Show confirm button if not confirmed yet
            if (!healthCheck.isConfirmedByGuardian()) {
                btnConfirm.setVisibility(View.VISIBLE);
                btnConfirm.setOnClickListener(v -> confirmHealthCheck());
            }
        }

        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(HealthCheckViewModel.class);

        viewModel.getConfirmSuccess().observe(this, success -> {
            if (success != null && success) {
                Toast.makeText(requireContext(), "Đã xác nhận phiếu khám", Toast.LENGTH_SHORT).show();
                dismiss();
                // Notify parent to refresh list
                if (getParentFragment() instanceof CheckupFormsBottomSheet) {
                    // Refresh will happen automatically via LiveData
                }
            }
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmHealthCheck() {
        if (healthCheck != null) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Xác nhận")
                    .setMessage("Bạn có chắc chắn muốn xác nhận phiếu khám này?")
                    .setPositiveButton("Xác nhận", (dialog, which) -> {
                        viewModel.confirmHealthCheck(healthCheck.getFormId());
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        }
    }
}
