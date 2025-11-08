package com.svu.taskmanager;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.svu.taskmanager.fragments.NotesFragment;
import com.svu.taskmanager.fragments.TasksFragment;

public class MainActivity extends BaseActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_tasks) { loadFragment(new TasksFragment()); return true; }
            else if (id == R.id.nav_notes) { loadFragment(new NotesFragment()); return true; }
            else if (id == R.id.nav_settings) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); return true; }
            else if (id == R.id.nav_reports) { startActivity(new Intent(MainActivity.this, ReportsActivity.class)); return true; }
            return false;
        });
        bottomNav.setSelectedItemId(R.id.nav_tasks);
    }
    private void loadFragment(Fragment fragment) {
        FragmentTransaction tx = getSupportFragmentManager().beginTransaction();
        tx.replace(R.id.container, fragment);
        tx.commit();
    }
}