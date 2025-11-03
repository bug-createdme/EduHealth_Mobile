package com.example.eduhealth_mobile.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.models.MedicalEvent;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EventDetailBottomSheet extends BottomSheetDialogFragment {
    private static final String ARG_EVENT = "event";

    private MedicalEvent event;

    public static EventDetailBottomSheet newInstance(MedicalEvent event) {
        EventDetailBottomSheet fragment = new EventDetailBottomSheet();
        Bundle args = new Bundle();
        args.putString(ARG_EVENT, new Gson().toJson(event));
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_event_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        if (getArguments() != null) {
            String json = getArguments().getString(ARG_EVENT);
            event = new Gson().fromJson(json, MedicalEvent.class);
        }

        setupViews(view);
    }

    private void setupViews(View view) {
        TextView tvEventTitle = view.findViewById(R.id.tvEventTitle);
        TextView tvEventDate = view.findViewById(R.id.tvEventDate);
        TextView tvEventDescription = view.findViewById(R.id.tvEventDescription);
        TextView tvImagesLabel = view.findViewById(R.id.tvImagesLabel);
        TextView tvVideosLabel = view.findViewById(R.id.tvVideosLabel);
        RecyclerView recyclerViewImages = view.findViewById(R.id.recyclerViewImages);
        RecyclerView recyclerViewVideos = view.findViewById(R.id.recyclerViewVideos);
        MaterialButton btnClose = view.findViewById(R.id.btnClose);

        if (event != null) {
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

            // Show images if available
            if (event.getImages() != null && !event.getImages().isEmpty()) {
                tvImagesLabel.setVisibility(View.VISIBLE);
                recyclerViewImages.setVisibility(View.VISIBLE);
                recyclerViewImages.setLayoutManager(
                    new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
                // TODO: Set adapter for images
            }

            // Show videos if available
            if (event.getVideos() != null && !event.getVideos().isEmpty()) {
                tvVideosLabel.setVisibility(View.VISIBLE);
                recyclerViewVideos.setVisibility(View.VISIBLE);
                recyclerViewVideos.setLayoutManager(
                    new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
                // TODO: Set adapter for videos
            }
        }

        btnClose.setOnClickListener(v -> dismiss());
    }
}
