package com.svu.taskmanager.receiver;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import com.svu.taskmanager.db.DBHelper;
import com.svu.taskmanager.util.AlarmScheduler;

public class BootReceiver extends BroadcastReceiver {
    @SuppressLint("UnsafeProtectedBroadcastReceiver")
    @Override public void onReceive(Context context, Intent intent) {
        DBHelper db = new DBHelper(context);
        Cursor c = db.getPendingReminders();
        while (c.moveToNext()) {
            c.getLong(0);
            long taskId = c.getLong(1);
            String time = c.getString(2);
            AlarmScheduler.schedule(context, taskId, time, "موعد المهمة");
        }
        c.close();
    }
}