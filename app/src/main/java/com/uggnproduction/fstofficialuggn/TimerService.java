package com.uggnproduction.fstofficialuggn;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class TimerService extends Service {

    public static final String EXTRA_TIME = "extra_time";
    public static final String EXTRA_START = "extra_start";

    private long remainingTimeMillis = 0;
    private boolean isRunning = false;

    private Handler handler = new Handler();
    private Runnable ticker;
    private NotificationManager nm;

    @Override
    public void onCreate() {
        super.onCreate();
        nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("timer_channel", "Timer", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(channel);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        long time = intent.getLongExtra(EXTRA_TIME, 0);
        boolean start = intent.getBooleanExtra(EXTRA_START, false);

        if (time > 0) remainingTimeMillis = time;
        if (start && !isRunning) startTicker();

        return START_STICKY;
    }

    private void startTicker() {
        isRunning = true;

        ticker = new Runnable() {
            @Override
            public void run() {
                if (remainingTimeMillis <= 0) {
                    stopSelf();
                    return;
                }
                remainingTimeMillis -= 10;
                updateNotification(remainingTimeMillis);
                handler.postDelayed(this, 10);
            }
        };
        handler.post(ticker);
    }

    private void updateNotification(long millis) {
        String text = formatTime(millis);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "timer_channel")
                .setContentTitle("Таймер")
                .setContentText(text)
                .setSmallIcon(R.drawable.ic_timer)
                .setOngoing(true);

        Notification n = builder.build();

        startForeground(1, n);
    }

    private String formatTime(long millis) {
        int hours = (int) (millis / 3600_000);
        int minutes = (int) ((millis % 3600_000) / 60_000);
        int seconds = (int) ((millis % 60_000) / 1000);
        int ms = (int) (millis % 1000);

        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, ms);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (ticker != null) handler.removeCallbacks(ticker);
        isRunning = false;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) { return null; }

    public long getRemainingTime() { return remainingTimeMillis; }
    public boolean isRunning() { return isRunning; }
}
