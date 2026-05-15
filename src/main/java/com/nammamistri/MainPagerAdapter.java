package com.nammamistri;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {

    public MainPagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0: return new CalculatorFragment();
            case 1: return new LabourFragment();
            case 2: return new PhotosFragment();
            case 3: return new RatesFragment();
            default: return new CalculatorFragment();
        }
    }

    @Override
    public int getItemCount() { return 4; }
}
