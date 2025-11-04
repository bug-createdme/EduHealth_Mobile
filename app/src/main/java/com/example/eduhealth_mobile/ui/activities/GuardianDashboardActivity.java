package com.example.eduhealth_mobile.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Menu;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.ActivityGuardianDashboardBinding;
import com.example.eduhealth_mobile.ui.fragments.CheckupFragment;
import com.example.eduhealth_mobile.ui.fragments.ChildrenFragment;
import com.example.eduhealth_mobile.ui.fragments.HomeFragment;
import com.example.eduhealth_mobile.ui.fragments.MedicationFragment;
import com.example.eduhealth_mobile.ui.fragments.VaccineFragment;
import com.example.eduhealth_mobile.utils.PreferencesHelper;
import com.example.eduhealth_mobile.viewmodel.GuardianDashboardViewModel;
import com.google.android.material.navigation.NavigationBarView;

/**
 * Guardian Dashboard Activity with Bottom Navigation
 */
public class GuardianDashboardActivity extends AppCompatActivity {
    private ActivityGuardianDashboardBinding binding;
    private GuardianDashboardViewModel viewModel;
    private PreferencesHelper preferencesHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGuardianDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferencesHelper = new PreferencesHelper(this);
        
        // Check if logged in
        if (!preferencesHelper.isLoggedIn() || !preferencesHelper.isGuardian()) {
            navigateToLogin();
            return;
        }

        viewModel = new ViewModelProvider(this).get(GuardianDashboardViewModel.class);

        setupToolbar();
        setupViewPager();
        setupBottomNavigation();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.menu_home);
        }

        // Header notification bell action
        binding.headerCard.findViewById(R.id.btnNotification).setOnClickListener(v -> {
            showNotifications();
        });

        // Header profile quick action
        binding.headerCard.findViewById(R.id.btnProfile).setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
        });
        
        // Load notification count
        loadNotificationCount();
    }
    
    private void showNotifications() {
        showNotificationPopup();
    }
    
    private void showNotificationPopup() {
        // Inflate popup layout
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);
        android.view.View popupView = inflater.inflate(R.layout.popup_notifications, null);
        
        // Create PopupWindow
        final android.widget.PopupWindow popupWindow = new android.widget.PopupWindow(
            popupView,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        );
        
        // Setup RecyclerView
        androidx.recyclerview.widget.RecyclerView recyclerView = popupView.findViewById(R.id.notificationsRecyclerView);
        android.widget.ProgressBar progressBar = popupView.findViewById(R.id.progressBar);
        android.view.View emptyView = popupView.findViewById(R.id.emptyView);
        android.widget.TextView viewAllText = popupView.findViewById(R.id.viewAllText);
        
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));
        com.example.eduhealth_mobile.ui.adapters.NotificationAdapter adapter = 
            new com.example.eduhealth_mobile.ui.adapters.NotificationAdapter();
        
        adapter.setClickListener(notification -> {
            popupWindow.dismiss();
            android.widget.Toast.makeText(this, notification.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
        });
        
        recyclerView.setAdapter(adapter);
        
        // Load notifications
        progressBar.setVisibility(android.view.View.VISIBLE);
        viewModel.getNotifications().observe(this, notifications -> {
            progressBar.setVisibility(android.view.View.GONE);
            
            if (notifications != null && !notifications.isEmpty()) {
                // Show only first 5 notifications in popup
                java.util.List<com.example.eduhealth_mobile.models.Notification> limitedList = 
                    notifications.size() > 5 ? notifications.subList(0, 5) : notifications;
                adapter.setNotifications(limitedList);
                recyclerView.setVisibility(android.view.View.VISIBLE);
                emptyView.setVisibility(android.view.View.GONE);
            } else {
                recyclerView.setVisibility(android.view.View.GONE);
                emptyView.setVisibility(android.view.View.VISIBLE);
            }
        });
        
        // View all button
        viewAllText.setOnClickListener(v -> {
            popupWindow.dismiss();
            android.content.Intent intent = new android.content.Intent(this, NotificationsActivity.class);
            startActivity(intent);
        });
        
        // Show popup below notification bell
        android.view.View anchorView = binding.headerCard.findViewById(R.id.btnNotification);
        popupWindow.setElevation(16f);
        popupWindow.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        popupWindow.setOutsideTouchable(true);
        popupWindow.setFocusable(true);
        
        // Position popup below the bell icon
        int[] location = new int[2];
        anchorView.getLocationOnScreen(location);
        int xOffset = location[0] - 280; // Align to right edge
        int yOffset = 8; // Small gap below icon
        
        popupWindow.showAsDropDown(anchorView, xOffset, yOffset);
    }
    
    private void loadNotificationCount() {
        viewModel.getNotifications().observe(this, notifications -> {
            if (notifications != null && !notifications.isEmpty()) {
                int unreadCount = 0;
                for (com.example.eduhealth_mobile.models.Notification notif : notifications) {
                    if (!notif.isRead()) {
                        unreadCount++;
                    }
                }
                updateNotificationBadge(unreadCount);
            }
        });
    }
    
    private void updateNotificationBadge(int count) {
        android.widget.TextView badge = binding.headerCard.findViewById(R.id.notificationBadge);
        if (count > 0) {
            badge.setVisibility(android.view.View.VISIBLE);
            badge.setText(count > 99 ? "99+" : String.valueOf(count));
        } else {
            badge.setVisibility(android.view.View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupViewPager() {
        DashboardPagerAdapter adapter = new DashboardPagerAdapter(this);
        binding.viewPager.setAdapter(adapter);
        binding.viewPager.setUserInputEnabled(false); // Disable swipe
    }

    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                
                if (itemId == R.id.nav_home) {
                    binding.viewPager.setCurrentItem(0, false);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(R.string.menu_home);
                    }
                    return true;
                } else if (itemId == R.id.nav_children) {
                    binding.viewPager.setCurrentItem(1, false);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(R.string.menu_children);
                    }
                    return true;
                } else if (itemId == R.id.nav_checkup) {
                    binding.viewPager.setCurrentItem(2, false);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(R.string.menu_checkup);
                    }
                    return true;
                } else if (itemId == R.id.nav_vaccine) {
                    binding.viewPager.setCurrentItem(3, false);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(R.string.menu_vaccine);
                    }
                    return true;
                } else if (itemId == R.id.nav_medication) {
                    binding.viewPager.setCurrentItem(4, false);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(R.string.menu_medication);
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    /**
     * ViewPager Adapter for 5 fragments (Profile moved to toolbar action)
     */
    private static class DashboardPagerAdapter extends FragmentStateAdapter {
        public DashboardPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new HomeFragment();
                case 1:
                    return new ChildrenFragment();
                case 2:
                    return new CheckupFragment();
                case 3:
                    return new VaccineFragment();
                case 4:
                    return new MedicationFragment();
                default:
                    return new HomeFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 5;
        }
    }
}
