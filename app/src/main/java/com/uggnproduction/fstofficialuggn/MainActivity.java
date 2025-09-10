package com.uggnproduction.fstofficialuggn;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Button time;
    private Button timer;
    private Button stopwatch;
    private MediaPlayer mp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mp = MediaPlayer.create(this, R.raw.click);

        time = findViewById(R.id.time);
        timer = findViewById(R.id.timer);
        stopwatch = findViewById(R.id.stopwatch);

        time.setOnClickListener(v -> {
            mp.start();
            Intent intent = new Intent(this, Time.class);
            startActivity(intent);
        });

        timer.setOnClickListener(v -> {
            mp.start();
            Intent intent = new Intent(this, Timer.class);
            startActivity(intent);
        });

        stopwatch.setOnClickListener(v -> {
            mp.start();
            Intent intent = new Intent(this, StopWatch.class);
            startActivity(intent);
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        mp.start();
        moveTaskToBack(true); // сворачивает приложение в фон
    }
}