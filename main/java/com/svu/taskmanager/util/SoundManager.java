package com.svu.taskmanager.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.SoundPool;
import com.svu.taskmanager.R;

public class SoundManager {
    private static final String PREF = "prefs"; private static final String KEY_SOUND = "sound_enabled";
    private final SoundPool soundPool; private final int clickSound; private final Context ctx;
    public SoundManager(Context c) {
        this.ctx = c;
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder().setAudioAttributes(attrs).setMaxStreams(1).build();
        int id;
        try { id = soundPool.load(c, R.raw.notification, 1); } catch (Exception e) { id = 0; }
        clickSound = id;
    }
    public void playClick() {
        if (isEnabled(ctx) && clickSound != 0) { soundPool.play(clickSound, 1, 1, 1, 0, 1); }
    }
    public void release() { soundPool.release(); }
    public static boolean isEnabled(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return p.getBoolean(KEY_SOUND, true);
    }
    public static void setEnabled(Context c, boolean enabled) {
        SharedPreferences p = c.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        p.edit().putBoolean(KEY_SOUND, enabled).apply();
    }
}