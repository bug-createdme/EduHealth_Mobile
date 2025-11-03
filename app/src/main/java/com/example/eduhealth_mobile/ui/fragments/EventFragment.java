package com.example.eduhealth_mobile.ui.fragments;

import android.app.DatePickerDialog;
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

import com.example.eduhealth_mobile.databinding.FragmentEventBinding;
import com.example.eduhealth_mobile.models.MedicalEvent;
import com.example.eduhealth_mobile.ui.adapters.MedicalEventAdapter;
import com.example.eduhealth_mobile.viewmodel.MedicalEventViewModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Fragment for Medical Events
 * Shows list of medical events with date filter
 */
public class EventFragment extends Fragment {
    private FragmentEventBinding binding;
    private MedicalEventViewModel viewModel;
    private MedicalEventAdapter adapter;
    private List<MedicalEvent> events = new ArrayList<>();
    private int selectedMonth = -1;
    private int selectedYear = -1;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentEventBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupViewModel();
        setupRecyclerView();
        setupSwipeRefresh();
        setupDateFilter();
        observeData();
        loadData();
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MedicalEventViewModel.class);
    }

    private void setupRecyclerView() {
        adapter = new MedicalEventAdapter(events, event -> {
            showEventDetails(event);
        });
        
        binding.recyclerViewEvent.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewEvent.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        binding.swipeRefreshEvent.setOnRefreshListener(this::loadData);
    }

    private void setupDateFilter() {
        binding.btnSelectMonth.setOnClickListener(v -> showMonthPicker());
    }

    private void observeData() {
        viewModel.getMedicalEvents().observe(getViewLifecycleOwner(), medicalEvents -> {
            binding.swipeRefreshEvent.setRefreshing(false);
            
            if (medicalEvents != null && !medicalEvents.isEmpty()) {
                events.clear();
                events.addAll(medicalEvents);
                adapter.notifyDataSetChanged();
                
                binding.recyclerViewEvent.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
            } else {
                binding.recyclerViewEvent.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            binding.swipeRefreshEvent.setRefreshing(false);
            if (error != null && !error.isEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadData() {
        binding.swipeRefreshEvent.setRefreshing(true);
        if (selectedMonth > 0 && selectedYear > 0) {
            viewModel.loadMedicalEventsByMonth(selectedMonth, selectedYear);
        } else {
            viewModel.loadMedicalEvents();
        }
    }

    private void showMonthPicker() {
        Calendar calendar = Calendar.getInstance();
        int year = selectedYear > 0 ? selectedYear : calendar.get(Calendar.YEAR);
        int month = selectedMonth > 0 ? selectedMonth - 1 : calendar.get(Calendar.MONTH);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            requireContext(),
            (view, selectedYear, selectedMonth, selectedDay) -> {
                this.selectedYear = selectedYear;
                this.selectedMonth = selectedMonth + 1;
                
                String monthText = String.format("%02d/%d", this.selectedMonth, this.selectedYear);
                binding.btnSelectMonth.setText(monthText);
                loadData();
            },
            year, month, 1
        );
        
        datePickerDialog.show();
    }

    private void showEventDetails(MedicalEvent event) {
        EventDetailBottomSheet bottomSheet = EventDetailBottomSheet.newInstance(event);
        bottomSheet.show(getParentFragmentManager(), "event_detail");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
