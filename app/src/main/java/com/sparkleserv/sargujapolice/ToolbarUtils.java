package com.sparkleserv.sargujapolice;

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

public class ToolbarUtils {

    public static void enableBackButton(Fragment fragment) {
        if (!(fragment.requireActivity() instanceof AppCompatActivity)) return;

        AppCompatActivity activity = (AppCompatActivity) fragment.requireActivity();

        // Show the back arrow
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            activity.getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Handle the back arrow click
        MenuHost menuHost = activity;
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {}

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == android.R.id.home) {
                    activity.onBackPressed();
                    return true;
                }
                return false;
            }
        }, fragment.getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    public static void disableBackButton(Fragment fragment) {
        if (!(fragment.requireActivity() instanceof AppCompatActivity)) return;

        AppCompatActivity activity = (AppCompatActivity) fragment.requireActivity();

        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
    }

}
