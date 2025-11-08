package com.svu.taskmanager;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.svu.taskmanager.util.ThemeManager;
import com.svu.taskmanager.util.SoundManager;

public class BaseActivity extends AppCompatActivity {
    protected SoundManager soundManager;
    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        ThemeManager.apply(this);
        super.onCreate(savedInstanceState);
        soundManager = new SoundManager(this);
    }
    @Override protected void onDestroy() {
        super.onDestroy();
        if (soundManager != null) soundManager.release();
    }
}