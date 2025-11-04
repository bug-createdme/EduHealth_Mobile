package com.example.eduhealth_mobile.ui.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.ActivityNotificationsBinding;
import com.example.eduhealth_mobile.models.Notification;
import com.example.eduhealth_mobile.ui.adapters.NotificationAdapter;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public class NotificationsActivity extends AppCompatActivity {
    private ActivityNotificationsBinding binding;
    private GuardianDashboardViewModel viewModel;
    private NotificationAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupToolbar();
        setupRecyclerView();
        setupViewModel();
        loadNotifications();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new NotificationAdapter();
        adapter.setClickListener(notification -> {
            // Handle notification click
            Toast.makeText(this, notification.getMessage(), Toast.LENGTH_SHORT).show();
        });
        
        binding.recyclerViewNotifications.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewNotifications.setAdapter(adapter);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(GuardianDashboardViewModel.class);
    }

    private void loadNotifications() {
        binding.progressBar.setVisibility(View.VISIBLE);
        
        viewModel.getNotifications().observe(this, notificationList -> {
            binding.progressBar.setVisibility(View.GONE);
            
            if (notificationList != null && !notificationList.isEmpty()) {
                adapter.setNotifications(notificationList);
                
                binding.recyclerViewNotifications.setVisibility(View.VISIBLE);
                binding.emptyView.setVisibility(View.GONE);
            } else {
                binding.recyclerViewNotifications.setVisibility(View.GONE);
                binding.emptyView.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
