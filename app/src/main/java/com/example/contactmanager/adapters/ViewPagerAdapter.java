package com.example.contactmanager.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.contactmanager.fragments.AllContactsFragment;
import com.example.contactmanager.fragments.BlockedFragment;
import com.example.contactmanager.fragments.DialerFragment;
import com.example.contactmanager.fragments.FavoritesFragment;

public class ViewPagerAdapter extends FragmentStateAdapter {

    private AllContactsFragment allContactsFragment;
    private FavoritesFragment favoritesFragment;
    private BlockedFragment blockedFragment;

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                allContactsFragment = new AllContactsFragment();
                return allContactsFragment;
            case 1:
                favoritesFragment = new FavoritesFragment();
                return favoritesFragment;
            case 2:
                blockedFragment = new BlockedFragment();
                return blockedFragment;
            case 3:
                return new DialerFragment();
            default:
                return new AllContactsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 4;
    }

    public void filterContacts(String query) {
        if (allContactsFragment != null) {
            allContactsFragment.filterContacts(query);
        }
        if (favoritesFragment != null) {
            favoritesFragment.filterContacts(query);
        }
        if (blockedFragment != null) {
            blockedFragment.filterContacts(query);
        }
    }
}