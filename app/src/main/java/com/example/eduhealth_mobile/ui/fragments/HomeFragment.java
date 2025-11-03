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

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.FragmentHomeBinding;
import com.example.eduhealth_mobile.models.GuardianVaccineResponse;
import com.example.eduhealth_mobile.models.Notification;
import com.example.eduhealth_mobile.ui.adapters.NotificationAdapter;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;

import java.util.List;

/**
 * Home Fragment - Dashboard overview
 */
public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private GuardianDashboardViewModel viewModel;
    private NotificationAdapter notificationAdapter;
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
        setupRecyclerView();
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

    private void setupRecyclerView() {
        notificationAdapter = new NotificationAdapter();
        binding.notificationsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.notificationsRecyclerView.setAdapter(notificationAdapter);

        notificationAdapter.setClickListener(notification -> {
            // If unread, mark as read when tapped, then refresh list
            if (!notification.isRead()) {
                java.util.List<Integer> ids = java.util.Collections.singletonList(notification.getNotiId());
                viewModel.markNotificationsAsRead(ids).observe(getViewLifecycleOwner(), success -> {
                    if (Boolean.TRUE.equals(success)) {
                        loadData();
                    } else {
                        Toast.makeText(requireContext(), R.string.error_mark_notifications, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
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

        // Load notifications
        viewModel.getNotifications().observe(getViewLifecycleOwner(), this::handleNotifications);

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
            // no-op
        }
    }

    private void handleNotifications(List<Notification> notifications) {
        if (notifications != null && !notifications.isEmpty()) {
            notificationAdapter.setNotifications(notifications);
            binding.notificationsRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateLayout.setVisibility(View.GONE);
        } else {
            binding.notificationsRecyclerView.setVisibility(View.GONE);
            binding.emptyStateLayout.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
