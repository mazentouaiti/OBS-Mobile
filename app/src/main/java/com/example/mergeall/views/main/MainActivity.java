package com.example.mergeall.views.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.example.mergeall.R;
import com.example.mergeall.views.auth.ProfileActivity;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        // Check authentication
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, com.example.mergeall.views.auth.LoginActivity.class));
            finish();
            return;
        }

        setupUI();
    }

    private void setupUI() {
        // Setup toolbar
        setSupportActionBar(findViewById(R.id.toolbar));

        // Setup ViewPager and Tabs
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);

        // Create adapter for tabs (we'll implement this)
        MainPagerAdapter pagerAdapter = new MainPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("Streams"); break;
                case 1: tab.setText("Videos"); break;
                case 2: tab.setText("Following"); break;
            }
        }).attach();

        // Setup Bottom Navigation
        bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                viewPager.setCurrentItem(0);
                return true;
            } else if (itemId == R.id.nav_explore) {
                viewPager.setCurrentItem(1);
                return true;
            } else if (itemId == R.id.nav_notifications) {
                // Open notifications
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        // Setup FAB for OBS/Create
        FloatingActionButton fabCreate = findViewById(R.id.fabCreate);
        fabCreate.setOnClickListener(v -> {
            // TODO: Open OBS/Create activity
            Intent intent = new Intent(this, CreateContentActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, com.example.mergeall.views.auth.LoginActivity.class));
            finish();
        }
    }
}