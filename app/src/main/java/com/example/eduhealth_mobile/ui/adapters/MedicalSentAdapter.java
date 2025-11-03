package com.example.eduhealth_mobile.ui.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.models.MedicalSent;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.util.List;

public class MedicalSentAdapter extends RecyclerView.Adapter<MedicalSentAdapter.MedicalSentViewHolder> {
    private final List<MedicalSent> medicalSents;
    private final OnMedicationActionListener listener;

    public interface OnMedicationActionListener {
        void onEdit(MedicalSent medicalSent);
        void onDelete(MedicalSent medicalSent);
    }

    public MedicalSentAdapter(List<MedicalSent> medicalSents, OnMedicationActionListener listener) {
        this.medicalSents = medicalSents;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedicalSentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medication, parent, false);
        return new MedicalSentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicalSentViewHolder holder, int position) {
        MedicalSent medicalSent = medicalSents.get(position);
        holder.bind(medicalSent, listener);
    }

    @Override
    public int getItemCount() {
        return medicalSents.size();
    }

    static class MedicalSentViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvStudentName;
        private final TextView tvMedicineName;
        private final TextView tvNote;
        private final Chip chipStatus;
        private final MaterialButton btnEdit;
        private final MaterialButton btnDelete;

        public MedicalSentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvMedicineName = itemView.findViewById(R.id.tvMedicineName);
            tvNote = itemView.findViewById(R.id.tvNote);
            chipStatus = itemView.findViewById(R.id.chipStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(MedicalSent medicalSent, OnMedicationActionListener listener) {
            tvStudentName.setText(medicalSent.getStudentName() != null ? medicalSent.getStudentName() : "N/A");
            tvMedicineName.setText(medicalSent.getMedicineName() != null ? medicalSent.getMedicineName() : "N/A");
            tvNote.setText(medicalSent.getNote() != null ? medicalSent.getNote() : "");

            // Set status
            String status = medicalSent.getStatus();
            if (status == null || status.isEmpty()) {
                status = "pending";
            }
            
            switch (status.toLowerCase()) {
                case "given":
                case "completed":
                    chipStatus.setText("Đã gửi");
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_light);
                    // Disable edit/delete for completed
                    btnEdit.setEnabled(false);
                    btnDelete.setEnabled(false);
                    btnEdit.setAlpha(0.5f);
                    btnDelete.setAlpha(0.5f);
                    break;
                case "rejected":
                    chipStatus.setText("Từ chối");
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_red_light);
                    break;
                case "pending":
                default:
                    chipStatus.setText("Chờ xử lý");
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light);
                    btnEdit.setEnabled(true);
                    btnDelete.setEnabled(true);
                    btnEdit.setAlpha(1f);
                    btnDelete.setAlpha(1f);
                    break;
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null && btnEdit.isEnabled()) {
                    listener.onEdit(medicalSent);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null && btnDelete.isEnabled()) {
                    listener.onDelete(medicalSent);
                }
            });
        }
    }
}
