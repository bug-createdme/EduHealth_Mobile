package com.example.eduhealth_mobile.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.eduhealth_mobile.R;
import com.example.eduhealth_mobile.databinding.ActivityGuardianDashboardBinding;
import com.example.eduhealth_mobile.ui.fragments.ChildrenFragment;
import com.example.eduhealth_mobile.ui.fragments.HomeFragment;
import com.example.eduhealth_mobile.ui.fragments.ProfileFragment;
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
                } else if (itemId == R.id.nav_vaccine) {
                    binding.viewPager.setCurrentItem(2, false);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(R.string.menu_vaccine);
                    }
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    binding.viewPager.setCurrentItem(3, false);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setTitle(R.string.menu_profile);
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
     * ViewPager Adapter for 4 fragments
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
                    return new VaccineFragment();
                case 3:
                    return new ProfileFragment();
                default:
                    return new HomeFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 4;
        }
    }
}
