package com.svu.taskmanager.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.svu.taskmanager.MainActivity;
import com.svu.taskmanager.R;

public class NotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "reminders";
    @Override public void onReceive(Context context, Intent intent) {
        long taskId = intent.getLongExtra("taskId", -1);
        String title = intent.getStringExtra("title");
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Reminders", NotificationManager.IMPORTANCE_HIGH);
            ch.enableLights(true); ch.setLightColor(Color.MAGENTA);
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_motivation)
                .setContentTitle("تذكير المهمة")
                .setContentText(title == null ? "حان موعد المهمة" : title)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH);
        nm.notify((int)taskId, b.build());
    }
}