package com.svu.taskmanager.util;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import com.svu.taskmanager.receiver.NotificationReceiver;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AlarmScheduler {
    @SuppressLint({"ObsoleteSdkInt", "MissingPermission"})
    public static void schedule(Context c, long taskId, String dateTime, String title) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            Date d = sdf.parse(dateTime);
            if (d == null) return;
            long triggerAt = d.getTime();
            Intent i = new Intent(c, NotificationReceiver.class);
            i.putExtra("taskId", taskId); i.putExtra("title", title);
            PendingIntent pi = PendingIntent.getBroadcast(c, (int)taskId, i,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                } else { am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi); }
            }
        } catch (ParseException e) { Log.e("AlarmScheduler", "Date parse error", e); }
    }
}