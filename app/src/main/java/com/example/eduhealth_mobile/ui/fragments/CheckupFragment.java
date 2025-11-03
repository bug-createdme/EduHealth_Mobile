package com.example.eduhealth_mobile.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.eduhealth_mobile.databinding.FragmentCheckupBinding;
import com.example.eduhealth_mobile.models.MedicalRecord;
import com.example.eduhealth_mobile.ui.adapters.CheckupAdapter;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment for Health Check (Checkup) feature
 * Shows list of children with health check information
 */
public class CheckupFragment extends Fragment {
    private FragmentCheckupBinding binding;
    private GuardianDashboardViewModel viewModel;
    private CheckupAdapter adapter;
    private List<MedicalRecord> records = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCheckupBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupViewModel();
        setupRecyclerView();
        setupSwipeRefresh();
        observeData();
        loadData();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(GuardianDashboardViewModel.class);
    }

    private void setupRecyclerView() {
        adapter = new CheckupAdapter(records, record -> {
            // Navigate to health check forms for this student
            showHealthCheckForms(record);
        });
        
        binding.recyclerViewCheckup.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewCheckup.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefreshCheckup.setOnRefreshListener(this::loadData);
    }

    private void observeData() {
        // Observe medical records list
        viewModel.getMedicalRecords().observe(getViewLifecycleOwner(), medicalRecords -> {
            binding.swipeRefreshCheckup.setRefreshing(false);
            
            if (medicalRecords != null && !medicalRecords.isEmpty()) {
                records.clear();
                records.addAll(medicalRecords);
                adapter.notifyDataSetChanged();
                
                binding.recyclerViewCheckup.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
            } else {
                binding.recyclerViewCheckup.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            binding.swipeRefreshCheckup.setRefreshing(false);
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadData() {
        binding.swipeRefreshCheckup.setRefreshing(true);
        viewModel.loadMedicalRecords();
    }

    private void showHealthCheckForms(MedicalRecord record) {
        // Navigate to health check forms list for this student
        CheckupFormsBottomSheet bottomSheet = CheckupFormsBottomSheet.newInstance(record);
        bottomSheet.show(getParentFragmentManager(), "checkup_forms");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
