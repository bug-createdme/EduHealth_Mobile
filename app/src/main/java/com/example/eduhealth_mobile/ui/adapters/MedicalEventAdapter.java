package com.example.eduhealth_mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.models.MedicalEvent;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MedicalEventAdapter extends RecyclerView.Adapter<MedicalEventAdapter.EventViewHolder> {
    private final List<MedicalEvent> events;
    private final OnEventClickListener listener;

    public interface OnEventClickListener {
        void onEventClick(MedicalEvent event);
    }

    public MedicalEventAdapter(List<MedicalEvent> events, OnEventClickListener listener) {
        this.events = events;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        MedicalEvent event = events.get(position);
        holder.bind(event, listener);
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvEventTitle;
        private final TextView tvEventDate;
        private final TextView tvEventDescription;
        private final MaterialButton btnViewDetails;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEventTitle = itemView.findViewById(R.id.tvEventTitle);
            tvEventDate = itemView.findViewById(R.id.tvEventDate);
            tvEventDescription = itemView.findViewById(R.id.tvEventDescription);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }

        public void bind(MedicalEvent event, OnEventClickListener listener) {
            tvEventTitle.setText(event.getTitle() != null ? event.getTitle() : "Sự kiện y tế");
            
            // Format date
            String date = event.getDate();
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
            tvEventDate.setText(date != null ? date : "N/A");

            tvEventDescription.setText(event.getDescription() != null ? event.getDescription() : "");

            btnViewDetails.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEventClick(event);
                }
            });
        }
    }
}
