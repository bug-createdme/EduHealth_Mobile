package com.example.eduhealth_mobile.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.models.HealthCheckResult;
import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.ui.adapters.HealthCheckAdapter;
import com.example.eduhealth_mobile.viewmodel.HealthCheckViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class CheckupFormsBottomSheet extends BottomSheetDialogFragment {
    private static final String ARG_STUDENT_ID = "student_id";
    private static final String ARG_STUDENT_NAME = "student_name";

    private HealthCheckViewModel viewModel;
    private HealthCheckAdapter adapter;
    private List<HealthCheckResult> healthChecks = new ArrayList<>();
    
    private RecyclerView recyclerView;
    private TextView tvStudentName;
    private TextView tvEmptyView;
    private MaterialButton btnClose;

    public static CheckupFormsBottomSheet newInstance(MedicalRecord record) {
        CheckupFormsBottomSheet fragment = new CheckupFormsBottomSheet();
        Bundle args = new Bundle();
        args.putInt(ARG_STUDENT_ID, record.getUserId());
        args.putString(ARG_STUDENT_NAME, record.getFullname());
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_checkup_forms, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize views
        tvStudentName = view.findViewById(R.id.tvStudentName);
        recyclerView = view.findViewById(R.id.recyclerViewHealthChecks);
        tvEmptyView = view.findViewById(R.id.tvEmptyView);
        btnClose = view.findViewById(R.id.btnClose);

        // Get arguments
        if (getArguments() != null) {
            String studentName = getArguments().getString(ARG_STUDENT_NAME);
            tvStudentName.setText(studentName);
        }

        setupRecyclerView();
        setupViewModel();
        loadHealthChecks();

        btnClose.setOnClickListener(v -> dismiss());
    }

    private void setupRecyclerView() {
        adapter = new HealthCheckAdapter(healthChecks, healthCheck -> {
            // Show detail dialog or navigate to detail screen
            showHealthCheckDetail(healthCheck);
        });
        
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(HealthCheckViewModel.class);
        
        viewModel.getHealthCheckResults().observe(getViewLifecycleOwner(), results -> {
            if (results != null && !results.isEmpty()) {
                healthChecks.clear();
                healthChecks.addAll(results);
                adapter.notifyDataSetChanged();
                
                recyclerView.setVisibility(View.VISIBLE);
                tvEmptyView.setVisibility(View.GONE);
            } else {
                recyclerView.setVisibility(View.GONE);
                tvEmptyView.setVisibility(View.VISIBLE);
            }
        });
        
        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadHealthChecks() {
        if (getArguments() != null) {
            int studentId = getArguments().getInt(ARG_STUDENT_ID);
            viewModel.loadHealthChecksByStudent(studentId);
        }
    }

    private void showHealthCheckDetail(HealthCheckResult healthCheck) {
        // Create detail dialog or navigate
        HealthCheckDetailDialog dialog = HealthCheckDetailDialog.newInstance(healthCheck);
        dialog.show(getParentFragmentManager(), "health_check_detail");
    }
}
