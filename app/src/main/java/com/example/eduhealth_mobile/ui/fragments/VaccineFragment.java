package com.example.eduhealth_mobile.ui.fragments;

import android.app.AlertDialog;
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

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.FragmentVaccineBinding;
import com.example.eduhealth_mobile.models.GuardianVaccineResponse;
import com.example.eduhealth_mobile.models.VaccineHistory;
import com.example.eduhealth_mobile.ui.adapters.VaccineAdapter;
import com.example.eduhealth_mobile.utils.Constants;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.VaccineViewModel;

/**
 * Vaccine Fragment - Vaccine management with confirmation
 */
public class VaccineFragment extends Fragment {
    private FragmentVaccineBinding binding;
    private VaccineViewModel viewModel;
    private VaccineAdapter adapter;
    private PreferencesHelper preferencesHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentVaccineBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferencesHelper = new PreferencesHelper(requireContext());
        viewModel = new ViewModelProvider(this).get(VaccineViewModel.class);

        setupRecyclerView();
        setupSwipeRefresh();
        loadVaccines();
    }

    private void setupRecyclerView() {
        adapter = new VaccineAdapter();
    binding.vaccineRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
    binding.vaccineRecyclerView.setAdapter(adapter);

        adapter.setClickListener(vaccine -> {
            // Only show dialog for pending vaccines
            if (Constants.VACCINE_STATUS_PENDING.equals(vaccine.getStatus())) {
                showConfirmDialog(vaccine);
            } else {
                Toast.makeText(requireContext(), 
                        getString(R.string.vaccine_already_processed), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSwipeRefresh() {
    binding.swipeRefreshLayout.setOnRefreshListener(this::loadVaccines);
    }

    private void loadVaccines() {
        binding.swipeRefreshLayout.setRefreshing(true);
        viewModel.getVaccines().observe(getViewLifecycleOwner(), this::handleVaccineResponse);
    }

    private void handleVaccineResponse(GuardianVaccineResponse response) {
    binding.swipeRefreshLayout.setRefreshing(false);

        if (response != null && response.getHistories() != null && !response.getHistories().isEmpty()) {
            java.util.List<com.example.eduhealth_mobile.models.VaccineHistory> flat = new java.util.ArrayList<>();
            for (com.example.eduhealth_mobile.models.GuardianVaccineResponse.VaccineData group : response.getHistories()) {
                if (group.getVaccineHistory() != null) {
                    for (com.example.eduhealth_mobile.models.VaccineHistory vh : group.getVaccineHistory()) {
                        // Attach student for display
                        vh.setStudent(group.getUser());
                        flat.add(vh);
                    }
                }
            }
            adapter.setVaccines(flat);
            binding.vaccineRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateLayout.setVisibility(View.GONE);
        } else {
            binding.vaccineRecyclerView.setVisibility(View.GONE);
            binding.emptyStateLayout.setVisibility(View.VISIBLE);
        }
    }

    private void showConfirmDialog(VaccineHistory vaccine) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_vaccine_title)
        .setMessage(getString(R.string.confirm_vaccine_message, 
            vaccine.getStudent() != null ? vaccine.getStudent().getFullname() : "",
            vaccine.getVaccineName()))
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                    confirmVaccine(vaccine.getVH_ID(), true);
                })
                .setNegativeButton(R.string.action_reject, (dialog, which) -> {
                    confirmVaccine(vaccine.getVH_ID(), false);
                })
                .setNeutralButton(R.string.action_cancel, null)
                .show();
    }

    private void confirmVaccine(int vaccineId, boolean approved) {
        viewModel.confirmVaccine(vaccineId, approved).observe(getViewLifecycleOwner(), success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(requireContext(), R.string.success_confirm_vaccine, Toast.LENGTH_SHORT).show();
                loadVaccines(); // Reload list
            } else {
                Toast.makeText(requireContext(), R.string.error_confirm_vaccine, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
