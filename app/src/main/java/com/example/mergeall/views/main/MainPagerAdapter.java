package com.example.mergeall.views.main;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // For now, return empty fragments
        // You can create proper fragments later
        switch (position) {
            case 0: // Streams
                return new PlaceholderFragment("Streams");
            case 1: // Videos
                return new PlaceholderFragment("Videos");
            case 2: // Following
                return new PlaceholderFragment("Following");
            default:
                return new PlaceholderFragment("Unknown");
        }
    }

    @Override
    public int getItemCount() {
        return 3; // 3 tabs: Streams, Videos, Following
    }
}