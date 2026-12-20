package com.example.tp;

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
        switch (position) {
            case 0:
                return new SensorsListFragment();
            case 1:
                return new TemperatureFragment();
            case 2:
                return new ToolsFragment();
            case 3:
                return new ShakeFragment();
            default:
                return new SensorsListFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}