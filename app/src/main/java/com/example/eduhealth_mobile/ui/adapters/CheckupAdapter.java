package com.example.eduhealth_mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.models.MedicalRecord;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class CheckupAdapter extends RecyclerView.Adapter<CheckupAdapter.CheckupViewHolder> {
    private final List<MedicalRecord> records;
    private final OnStudentClickListener listener;

    public interface OnStudentClickListener {
        void onStudentClick(MedicalRecord record);
    }

    public CheckupAdapter(List<MedicalRecord> records, OnStudentClickListener listener) {
        this.records = records;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CheckupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_checkup_student, parent, false);
        return new CheckupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CheckupViewHolder holder, int position) {
        MedicalRecord record = records.get(position);
        holder.bind(record, listener);
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class CheckupViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvStudentName;
        private final TextView tvClass;
        private final TextView tvGender;
        private final MaterialButton btnViewForms;

        public CheckupViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tvStudentName);
            tvClass = itemView.findViewById(R.id.tvClass);
            tvGender = itemView.findViewById(R.id.tvGender);
            btnViewForms = itemView.findViewById(R.id.btnViewForms);
        }

        public void bind(MedicalRecord record, OnStudentClickListener listener) {
            tvStudentName.setText(record.getFullname());
            tvClass.setText("Lớp: " + (record.getClassName() != null ? record.getClassName() : "N/A"));
            tvGender.setText(record.getGender() != null ? record.getGender() : "N/A");

            btnViewForms.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStudentClick(record);
                }
            });
        }
    }
}
