package com.example.eduhealth_mobile.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.FragmentHomeBinding;
import com.example.eduhealth_mobile.models.GuardianVaccineResponse;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;

/**
 * Home Fragment - Dashboard overview
 */
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private GuardianDashboardViewModel viewModel;
    private PreferencesHelper preferencesHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferencesHelper = new PreferencesHelper(requireContext());
        viewModel = new ViewModelProvider(requireActivity()).get(GuardianDashboardViewModel.class);

        setupUI();
        loadData();
    }

    private void setupUI() {
        // Welcome text
        String userName = preferencesHelper.getUserFullName();
        if (userName != null && !userName.isEmpty()) {
            binding.welcomeTextView.setText(getString(R.string.welcome_user, userName));
        }

        // SwipeRefresh
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadData);
    }

    private void loadData() {
        binding.swipeRefreshLayout.setRefreshing(true);

        // Load students count
        viewModel.getStudents().observe(getViewLifecycleOwner(), students -> {
            if (students != null) {
                binding.totalChildrenTextView.setText(String.valueOf(students.size()));
            } else {
                binding.totalChildrenTextView.setText("0");
            }
        });

        // Load vaccine statistics
        viewModel.getVaccines().observe(getViewLifecycleOwner(), this::handleVaccineResponse);

        binding.swipeRefreshLayout.setRefreshing(false);
    }

    private void handleVaccineResponse(GuardianVaccineResponse response) {
        if (response != null) {
            binding.totalVaccinesTextView.setText(String.valueOf(response.getTotalVaccine()));
            
            int needConfirm = response.getTotalNeedConfirm();
            binding.pendingVaccinesTextView.setText(String.valueOf(needConfirm));
        } else {
            binding.totalVaccinesTextView.setText("0");
            binding.pendingVaccinesTextView.setText("0");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
