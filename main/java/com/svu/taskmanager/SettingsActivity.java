package com.svu.taskmanager;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.Toast;

import com.svu.taskmanager.util.SoundManager;
import com.svu.taskmanager.util.ThemeManager;

public class SettingsActivity extends BaseActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        findViewById(R.id.rgTheme);
        RadioButton rbBlue = findViewById(R.id.rbBlue);
        RadioButton rbGreen = findViewById(R.id.rbGreen);
        RadioButton rbDark = findViewById(R.id.rbDark);
        CheckBox cbSound = findViewById(R.id.cbSound);
        Button btnSave = findViewById(R.id.btnSave);

        String theme = ThemeManager.getCurrentTheme(this);
        if ("blue".equals(theme)) rbBlue.setChecked(true);
        else if ("green".equals(theme)) rbGreen.setChecked(true);
        else rbDark.setChecked(true);
        cbSound.setChecked(SoundManager.isEnabled(this));

        btnSave.setOnClickListener(v -> { soundManager.playClick();
            if (rbBlue.isChecked()) ThemeManager.setTheme(this, "blue");
            else if (rbGreen.isChecked()) ThemeManager.setTheme(this, "green");
            else ThemeManager.setTheme(this, "dark");
            SoundManager.setEnabled(this, cbSound.isChecked());
            Toast.makeText(this, "تم الحفظ بنجاح", Toast.LENGTH_SHORT).show();
            recreate();
        });
    }
}