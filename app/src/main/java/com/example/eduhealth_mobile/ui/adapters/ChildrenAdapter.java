package com.example.eduhealth_mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.ItemChildCardBinding;
import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Children (MedicalRecord) list
 */
public class ChildrenAdapter extends RecyclerView.Adapter<ChildrenAdapter.ChildViewHolder> {
    private List<MedicalRecord> children = new ArrayList<>();
    private OnChildClickListener clickListener;

    public interface OnChildClickListener {
        void onChildClick(MedicalRecord child);
    }

    public void setClickListener(OnChildClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setChildren(List<MedicalRecord> children) {
        this.children = children != null ? children : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChildViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChildCardBinding binding = ItemChildCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChildViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChildViewHolder holder, int position) {
        MedicalRecord child = children.get(position);
        holder.bind(child);
    }

    @Override
    public int getItemCount() {
        return children.size();
    }

    class ChildViewHolder extends RecyclerView.ViewHolder {
        private final ItemChildCardBinding binding;

        public ChildViewHolder(ItemChildCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        clickListener.onChildClick(children.get(position));
                    }
                }
            });
        }

        public void bind(MedicalRecord child) {
            // Child info
            binding.childNameTextView.setText(child.getFullname());
            binding.childClassTextView.setText(child.getClassName());

            // Health info
            if (child.getHeight() > 0) {
                binding.heightTextView.setText(
                        binding.getRoot().getContext().getString(R.string.format_height, child.getHeight()));
            } else {
                binding.heightTextView.setText(R.string.not_available);
            }

            if (child.getWeight() > 0) {
                binding.weightTextView.setText(
                        binding.getRoot().getContext().getString(R.string.format_weight, child.getWeight()));
            } else {
                binding.weightTextView.setText(R.string.not_available);
            }

            if (child.getDateOfBirth() != null && !child.getDateOfBirth().isEmpty()) {
                int age = DateUtils.calculateAge(child.getDateOfBirth());
                binding.ageTextView.setText(
                        binding.getRoot().getContext().getString(R.string.format_age, age));
            } else {
                binding.ageTextView.setText(R.string.not_available);
            }

            if (child.getBloodType() != null && !child.getBloodType().isEmpty()) {
                binding.bloodTypeTextView.setText(child.getBloodType());
            } else {
                binding.bloodTypeTextView.setText(R.string.not_available);
            }

            if (child.getGender() != null && !child.getGender().isEmpty()) {
                binding.genderTextView.setText(child.getGender());
            } else {
                binding.genderTextView.setText(R.string.not_available);
            }
        }
    }
}
