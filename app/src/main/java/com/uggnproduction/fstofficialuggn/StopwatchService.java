package com.uggnproduction.fstofficialuggn;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class StopwatchService extends Service {

    public static final String CHANNEL_ID = "stopwatch_channel";
    private long baseTime = 0;
    private boolean isRunning = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Stopwatch Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification(String text) {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Секундомер")
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_timer) // замените на ваш drawable
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        baseTime = intent.getLongExtra("baseTime", 0);
        isRunning = intent.getBooleanExtra("isRunning", false);

        Notification n = buildNotification(getFormattedTime());
        startForeground(2, n);

        // Таймер обновления уведомления в фоне
        new Thread(() -> {
            while (isRunning) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) { }
                Notification updated = buildNotification(getFormattedTime());
                NotificationManager nm = getSystemService(NotificationManager.class);
                if (nm != null) nm.notify(2, updated);
            }
        }).start();

        return START_STICKY;
    }

    private String getFormattedTime() {
        long elapsed = System.currentTimeMillis() - baseTime;
        int hours = (int) (elapsed / 3600_000);
        int minutes = (int) ((elapsed % 3600_000) / 60_000);
        int seconds = (int) ((elapsed % 60_000) / 1000);
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
