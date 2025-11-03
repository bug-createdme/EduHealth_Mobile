package com.example.eduhealth_mobile.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.ItemVaccineBinding;
import com.example.eduhealth_mobile.models.VaccineHistory;
import com.example.eduhealth_mobile.utils.Constants;
import com.example.eduhealth_mobile.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Vaccine list
 */
public class VaccineAdapter extends RecyclerView.Adapter<VaccineAdapter.VaccineViewHolder> {
    private List<VaccineHistory> vaccines = new ArrayList<>();
    private OnVaccineClickListener clickListener;

    public interface OnVaccineClickListener {
        void onVaccineClick(VaccineHistory vaccine);
    }

    public void setClickListener(OnVaccineClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setVaccines(List<VaccineHistory> vaccines) {
        this.vaccines = vaccines != null ? vaccines : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VaccineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVaccineBinding binding = ItemVaccineBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new VaccineViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull VaccineViewHolder holder, int position) {
        VaccineHistory vaccine = vaccines.get(position);
        holder.bind(vaccine);
    }

    @Override
    public int getItemCount() {
        return vaccines.size();
    }

    class VaccineViewHolder extends RecyclerView.ViewHolder {
        private final ItemVaccineBinding binding;
        private final Context context;

        public VaccineViewHolder(ItemVaccineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            this.context = binding.getRoot().getContext();

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        clickListener.onVaccineClick(vaccines.get(position));
                    }
                }
            });
        }

        public void bind(VaccineHistory vaccine) {
            // Student name
            if (vaccine.getStudent() != null) {
                binding.studentNameTextView.setText(vaccine.getStudent().getFullname());
            } else {
                binding.studentNameTextView.setText(R.string.not_available);
            }

            // Vaccine info
            binding.vaccineNameTextView.setText(vaccine.getVaccineName());
            binding.vaccineTypeTextView.setText(
                    context.getString(R.string.format_vaccine_type, vaccine.getVaccinceType()));
            
            if (vaccine.getDateInjection() != null && !vaccine.getDateInjection().isEmpty()) {
                String formattedDate = DateUtils.formatDate(vaccine.getDateInjection());
                binding.vaccineDateTextView.setText(
                        context.getString(R.string.format_vaccine_date, formattedDate));
            } else {
                binding.vaccineDateTextView.setText(R.string.not_available);
            }

            // Status
            String status = vaccine.getStatus();
            binding.statusTextView.setText(getStatusText(status));
            binding.statusTextView.setBackgroundColor(getStatusColor(status));
        }

        private String getStatusText(String status) {
            if (status == null) return context.getString(R.string.status_unknown);
            
            switch (status) {
                case Constants.VACCINE_STATUS_PENDING:
                    return context.getString(R.string.status_pending);
                case Constants.VACCINE_STATUS_CONFIRMED:
                    return context.getString(R.string.status_confirmed);
                case Constants.VACCINE_STATUS_REJECTED:
                    return context.getString(R.string.status_rejected);
                case Constants.VACCINE_STATUS_COMPLETED:
                    return context.getString(R.string.status_completed);
                default:
                    return context.getString(R.string.status_unknown);
            }
        }

        private int getStatusColor(String status) {
            if (status == null) return ContextCompat.getColor(context, R.color.gray);
            
            switch (status) {
                case Constants.VACCINE_STATUS_PENDING:
                    return ContextCompat.getColor(context, R.color.vaccine_pending);
                case Constants.VACCINE_STATUS_CONFIRMED:
                    return ContextCompat.getColor(context, R.color.vaccine_confirmed);
                case Constants.VACCINE_STATUS_REJECTED:
                    return ContextCompat.getColor(context, R.color.vaccine_rejected);
                case Constants.VACCINE_STATUS_COMPLETED:
                    return ContextCompat.getColor(context, R.color.vaccine_completed);
                default:
                    return ContextCompat.getColor(context, R.color.gray);
            }
        }
    }
}
