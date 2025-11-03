package com.example.eduhealth_mobile.ui.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.models.HealthCheckResult;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HealthCheckAdapter extends RecyclerView.Adapter<HealthCheckAdapter.HealthCheckViewHolder> {
    private final List<HealthCheckResult> healthChecks;
    private final OnHealthCheckClickListener listener;

    public interface OnHealthCheckClickListener {
        void onHealthCheckClick(HealthCheckResult healthCheck);
    }

    public HealthCheckAdapter(List<HealthCheckResult> healthChecks, OnHealthCheckClickListener listener) {
        this.healthChecks = healthChecks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HealthCheckViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_health_check, parent, false);
        return new HealthCheckViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HealthCheckViewHolder holder, int position) {
        HealthCheckResult healthCheck = healthChecks.get(position);
        holder.bind(healthCheck, listener);
    }

    @Override
    public int getItemCount() {
        return healthChecks.size();
    }

    static class HealthCheckViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvDate;
        private final TextView tvHeight;
        private final TextView tvWeight;
        private final Chip chipStatus;

        public HealthCheckViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvHeight = itemView.findViewById(R.id.tvHeight);
            tvWeight = itemView.findViewById(R.id.tvWeight);
            chipStatus = itemView.findViewById(R.id.chipStatus);
        }

        public void bind(HealthCheckResult healthCheck, OnHealthCheckClickListener listener) {
            // Format date
            String date = healthCheck.getCreatedAt();
            if (date != null && date.length() >= 10) {
                date = date.substring(0, 10);
                // Convert from yyyy-MM-dd to dd/MM/yyyy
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

            // Set status chip
            String status = healthCheck.getStatus();
            if (status == null || status.isEmpty()) {
                if (healthCheck.isConfirmedByGuardian()) {
                    status = "Đã duyệt";
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light);
                } else {
                    status = "Chờ duyệt";
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light);
                }
            } else {
                switch (status.toLowerCase()) {
                    case "approved":
                    case "confirmed":
                        chipStatus.setText("Đã duyệt");
                        chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light);
                        break;
                    case "pending":
                        chipStatus.setText("Chờ duyệt");
                        chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light);
                        break;
                    default:
                        chipStatus.setText(status);
                        chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray);
                        break;
                }
            }
            chipStatus.setText(status);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHealthCheckClick(healthCheck);
                }
            });
        }
    }
}
