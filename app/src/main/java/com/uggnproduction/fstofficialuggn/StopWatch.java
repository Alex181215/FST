package com.uggnproduction.fstofficialuggn;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class StopWatch extends AppCompatActivity {

    private TextView speedText;

    private long[] tickSteps = {1, 10, 100, 1000};
    private int tickIndex = 0; // текущее значение
    private long tickDelay = tickSteps[tickIndex];

    private MediaPlayer mp;

    private Button time;
    private Button timer;
    private Button play;
    private Button flag;
    private Button typenumber;
    private Button zero;

    private ImageButton buttonPlus;
    private ImageButton buttonMinus;
    private TextView timeTextView;
    private LinearLayout digitalClockLayout;

    private Handler handler = new Handler();
    private Runnable stopwatchUpdater;

    private boolean isRunning = false;
    private long baseTime = 0;
    private long pauseOffset = 0;

    private int displayType = 0; // 0 = текстовый, 1 = электронный

    private RecyclerView lapRecyclerView;
    private List<Lap> lapList = new ArrayList<>();
    private LapAdapter lapAdapter;
    private final int MAX_LAPS = 100;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stop_watch);
        mp = MediaPlayer.create(this, R.raw.click);


        lapRecyclerView = findViewById(R.id.lapRecyclerView);
        lapAdapter = new LapAdapter(this, lapList);
        lapRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        lapRecyclerView.setAdapter(lapAdapter);


        time = findViewById(R.id.time);
        timer = findViewById(R.id.timer);
        play = findViewById(R.id.play);
        flag = findViewById(R.id.flag);
        typenumber = findViewById(R.id.typenumber);
        zero = findViewById(R.id.zero);
        buttonPlus = findViewById(R.id.buttonPlus);
        buttonMinus = findViewById(R.id.buttonMinus);
        timeTextView = findViewById(R.id.timeTextView);
        digitalClockLayout = findViewById(R.id.digitalClockLayout);
        speedText = findViewById(R.id.speedText);


        buttonPlus.setOnClickListener(v -> {
            mp.start();
            tickIndex = (tickIndex + 1) % tickSteps.length;
            tickDelay = tickSteps[tickIndex];
            speedText.setText(tickDelay + " ms");
        });

        buttonPlus.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(50).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(50).start();
                    break;
            }
            return false;
        });


        buttonMinus.setOnClickListener(v -> {
            mp.start();
            tickIndex = (tickIndex - 1 + tickSteps.length) % tickSteps.length;
            tickDelay = tickSteps[tickIndex];
            speedText.setText(tickDelay + " ms");
        });

        buttonMinus.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(50).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(50).start();
                    break;
            }
            return false;
        });


        // Навигация
        time.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mp.start();
             Intent intent = new Intent(StopWatch.this, Time.class);
             startActivity(intent);
            }
        });

        timer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mp.start();
             Intent intent = new Intent(StopWatch.this, Timer.class);
             startActivity(intent);
            }
        });


        // Play / Pause
        play.setOnClickListener(v -> {
            mp.start();
            if (isRunning) pauseStopwatch();
            else startStopwatch();
        });

        // Flag (пока пустая логика)
        flag.setOnClickListener(v -> {
            mp.start();
            if (lapList.size() >= MAX_LAPS) {
                Toast.makeText(this, "Максимум 100 отметок", Toast.LENGTH_SHORT).show();
                return;
            }
            String currentTime = getFormattedTime(); // метод для получения текущего времени
            lapList.add(0, new Lap(currentTime)); // добавляем в начало
            lapAdapter.notifyItemInserted(0);
            lapRecyclerView.scrollToPosition(0);
        });


        zero.setOnClickListener(v -> {
            mp.start();

            // Остановить секундомер, если он работает
            if (isRunning) pauseStopwatch();

            // Сброс счетчиков
            baseTime = 0;
            pauseOffset = 0;

            lapList.clear();
            lapAdapter.notifyDataSetChanged();


            // Обновить экран
            updateTime();
        });


        // Переключение режимов отображения
        typenumber.setOnClickListener(v -> {
            mp.start();
            displayType = (displayType + 1) % 2;
            updateTime(); // <-- вот это обновляет экран сразу
        });

        // Runnable для обновления
        stopwatchUpdater = new Runnable() {
            @Override
            public void run() {
                updateTime();
                handler.postDelayed(this, tickDelay);
            }
        };

        updateTime();
    }

    private void startStopwatch() {
        baseTime = System.currentTimeMillis() - pauseOffset;
        handler.post(stopwatchUpdater);
        isRunning = true;
        play.setText("⏸");
    }

    private void pauseStopwatch() {
        handler.removeCallbacks(stopwatchUpdater);
        pauseOffset = System.currentTimeMillis() - baseTime;
        isRunning = false;
        play.setText("▶");
    }

    private void updateTime() {
        long elapsed = isRunning ? (System.currentTimeMillis() - baseTime) : pauseOffset;

        int hours = (int) (elapsed / 3600_000);
        int minutes = (int) ((elapsed % 3600_000) / 60_000);
        int seconds = (int) ((elapsed % 60_000) / 1000);
        int ms = (int) (elapsed % 1000);

        String formatted = String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, ms);

        if (displayType == 0) {
            // Текстовый режим
            timeTextView.setVisibility(TextView.VISIBLE);
            digitalClockLayout.setVisibility(LinearLayout.GONE);
            timeTextView.setText(formatted);
        } else {
            // Электронный режим
            timeTextView.setVisibility(TextView.GONE);
            digitalClockLayout.setVisibility(LinearLayout.VISIBLE);
            digitalClockLayout.removeAllViews();

            for (char c : formatted.toCharArray()) {
                if (Character.isDigit(c)) {
                    ImageView digit = new ImageView(this);
                    int resId = getResources().getIdentifier("digit_" + c, "drawable", getPackageName());
                    if (resId != 0) digit.setImageResource(resId);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            dpToPx(40), dpToPx(80));
                    params.setMargins(dpToPx(2), 0, dpToPx(2), 0);
                    params.gravity = Gravity.CENTER_VERTICAL;
                    digit.setLayoutParams(params);
                    digit.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    digitalClockLayout.addView(digit);

                } else if (c == ':') {
                    ImageView colon = new ImageView(this);
                    int resId = getResources().getIdentifier("twotood", "drawable", getPackageName());
                    if (resId != 0) colon.setImageResource(resId);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            dpToPx(20), dpToPx(80));
                    params.setMargins(dpToPx(2), 0, dpToPx(2), 0);
                    params.gravity = Gravity.CENTER_VERTICAL;
                    colon.setLayoutParams(params);
                    colon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    digitalClockLayout.addView(colon);

                } else if (c == '.') {
                    // точка в контейнере 40x80, сама 12x12 снизу
                    LinearLayout dotContainer = new LinearLayout(this);
                    dotContainer.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                            dpToPx(40), dpToPx(80));
                    dotContainer.setLayoutParams(containerParams);
                    dotContainer.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

                    ImageView dot = new ImageView(this);
                    int resId = getResources().getIdentifier("tood", "drawable", getPackageName());
                    if (resId != 0) dot.setImageResource(resId);
                    LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(
                            dpToPx(12), dpToPx(12));
                    dotParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                    dot.setLayoutParams(dotParams);

                    dotContainer.addView(dot);
                    digitalClockLayout.addView(dotContainer);
                }
            }
        }
    }

    private String getFormattedTime() {
        long elapsed = isRunning ? (System.currentTimeMillis() - baseTime) : pauseOffset;

        int hours = (int) (elapsed / 3600_000);
        int minutes = (int) ((elapsed % 3600_000) / 60_000);
        int seconds = (int) ((elapsed % 60_000) / 1000);
        int ms = (int) (elapsed % 1000);

        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, ms);
    }


    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isRunning) pauseStopwatch();
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        mp.start();
        Intent intent = new Intent(StopWatch.this, MainActivity.class);
        startActivity(intent);
    }

}
