package com.uggnproduction.fstofficialuggn;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;



public class Time extends AppCompatActivity {

    private TextView speedText;
    private long[] tickSteps = {1, 10, 100, 1000};
    private int tickIndex = 0; // текущее значение
    private long tickDelay = tickSteps[tickIndex];


    private MediaPlayer mp;
    private Button timer;
    private Button stopwatch;
    private Button format1224;
    private Button typenumber;
    private ImageButton buttonPlus;
    private ImageButton buttonMinus;
    private TextView timeTextView;
    private LinearLayout digitalClockLayout;

    private Handler handler = new Handler();
    private Runnable timeUpdater;

    // Состояния
    private boolean is24HourFormat;
    private int displayType = 0; // 0 = цифровой, 1 = электронный

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_time);

        Toast.makeText(this, "Еуче", Toast.LENGTH_SHORT).show();

        mp = MediaPlayer.create(this, R.raw.click);

        prefs = getSharedPreferences("time_prefs", MODE_PRIVATE);
        is24HourFormat = prefs.getBoolean("is24HourFormat", true);
        displayType = prefs.getInt("displayType", 0);

        timer = findViewById(R.id.timer);
        stopwatch = findViewById(R.id.stopwatch);
        format1224 = findViewById(R.id.format1224);
        typenumber = findViewById(R.id.typenumber);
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

        // Переключение формата 12/24
        format1224.setOnClickListener(v -> {
            mp.start();
            is24HourFormat = !is24HourFormat;
            prefs.edit().putBoolean("is24HourFormat", is24HourFormat).apply();
        });

        // Переключение типа отображения (цифровой ↔ электронный)
        typenumber.setOnClickListener(v -> {
            mp.start();

            displayType = (displayType + 1) % 2;
            prefs.edit().putInt("displayType", displayType).apply();
        });

        // Обновление времени (интервал 50 ms — достаточно плавно и не сильно грузит)
        timeUpdater = new Runnable() {
            @Override
            public void run() {
                updateTime();
                handler.postDelayed(this, tickDelay);
            }
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(timeUpdater);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(timeUpdater);
    }

    private void updateTime() {
        long currentMillis = System.currentTimeMillis();
        Date now = new Date(currentMillis);

        String formatted = new SimpleDateFormat(
                is24HourFormat ? "HH:mm:ss.SSS" : "hh:mm:ss.SSS a",
                Locale.getDefault()
        ).format(now);

        if (displayType == 0) {
            // Цифровой режим (текст)
            timeTextView.setVisibility(TextView.VISIBLE);
            digitalClockLayout.setVisibility(LinearLayout.GONE);
            timeTextView.setText(formatted);
        } else {
            // Электронный режим (картинки)
            timeTextView.setVisibility(TextView.GONE);
            digitalClockLayout.setVisibility(LinearLayout.VISIBLE);
            digitalClockLayout.removeAllViews();

            int len = formatted.length();
            for (int i = 0; i < len; i++) {
                char c = formatted.charAt(i);

                if (c == ':') {
                    // двоеточие ':' — twotood.png
                    ImageView sepImg = new ImageView(this);
                    int resId = getResources().getIdentifier("twotood", "drawable", getPackageName());
                    if (resId != 0) sepImg.setImageResource(resId);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            dpToPx(20),
                            dpToPx(80)
                    );
                    params.setMargins(dpToPx(2), 0, dpToPx(2), 0);
                    params.gravity = Gravity.CENTER_VERTICAL;
                    sepImg.setLayoutParams(params);
                    sepImg.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    digitalClockLayout.addView(sepImg);

                } else if (c == '.') {
                    // точка '.' — tood.png, снизу цифр
                    LinearLayout dotContainer = new LinearLayout(this);
                    dotContainer.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                            dpToPx(40), dpToPx(80)
                    );
                    containerParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL; // <-- выравнивание контейнера
                    dotContainer.setLayoutParams(containerParams);

                    ImageView dotImg = new ImageView(this);
                    int resId = getResources().getIdentifier("tood", "drawable", getPackageName());
                    if (resId != 0) dotImg.setImageResource(resId);
                    LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(
                            dpToPx(12), dpToPx(12)
                    );
                    dotParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL; // <-- выравнивание самой точки
                    dotImg.setLayoutParams(dotParams);
                    dotImg.setScaleType(ImageView.ScaleType.FIT_CENTER);

                    dotContainer.addView(dotImg);
                    digitalClockLayout.addView(dotContainer);
                }


                else if (c == ' ' && i + 2 <= len - 1) {
                    String next = formatted.substring(i + 1).trim();
                    if (next.length() >= 2) {
                        String ampm = next.substring(0, 2).toUpperCase(Locale.ROOT);
                        if (ampm.equals("AM") || ampm.equals("PM")) {
                            String resName = ampm.toLowerCase(Locale.ROOT);
                            int resId = getResources().getIdentifier(resName, "drawable", getPackageName());
                            if (resId != 0) {
                                ImageView ampmImg = new ImageView(this);
                                ampmImg.setImageResource(resId);

                                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                                        dpToPx(120),
                                        dpToPx(200)
                                );
                                params.setMargins(dpToPx(6), 0, dpToPx(2), 0);
                                params.gravity = Gravity.CENTER_VERTICAL;
                                ampmImg.setLayoutParams(params);
                                ampmImg.setScaleType(ImageView.ScaleType.FIT_CENTER);
                                digitalClockLayout.addView(ampmImg);
                            }
                            i += 2;
                            continue;
                        }
                    }
                } else if (Character.isDigit(c)) {
                    ImageView digit = new ImageView(this);
                    int resId = getResources().getIdentifier("digit_" + c, "drawable", getPackageName());
                    if (resId != 0) digit.setImageResource(resId);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            dpToPx(40),
                            dpToPx(80)
                    );
                    params.setMargins(dpToPx(2), 0, dpToPx(2), 0);
                    params.gravity = Gravity.CENTER_VERTICAL;
                    digit.setLayoutParams(params);
                    digit.setScaleType(ImageView.ScaleType.FIT_CENTER);

                    digitalClockLayout.addView(digit);

                } else {
                    TextView tv = new TextView(this);
                    tv.setText(String.valueOf(c));
                    tv.setTextSize(20);
                    tv.setTypeface(Typeface.MONOSPACE);
                    tv.setTextColor(0xFFFFFFFF);
                    tv.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(dpToPx(2), 0, dpToPx(2), 0);
                    tv.setLayoutParams(params);
                    digitalClockLayout.addView(tv);
                }
            }
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        mp.start();
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
    }
}
