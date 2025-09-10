package com.uggnproduction.fstofficialuggn;

import android.app.AlertDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Timer extends AppCompatActivity {

    private android.os.Handler handler = new android.os.Handler();

    private TextView speedText;


    private long[] tickSteps = {1, 10, 100, 1000};
    private int tickIndex = 0; // текущее значение
    private long tickDelay = tickSteps[tickIndex];

    private MediaPlayer mp, bip;

    private Button time;
    private Button stopwatch;
    private Button playtime;
    private Button edittime;
    private Button typenumber;

    private ImageButton buttonPlus;
    private ImageButton buttonMinus;
    private LinearLayout digitalClockLayout;
    private TextView timeTextView;

    private boolean isRunning = false;
    private long remainingTimeMillis = 0;

    private int displayType = 1; // 0 = текст, 1 = электронный

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_timer);

        mp = MediaPlayer.create(this, R.raw.click);
        bip = MediaPlayer.create(this, R.raw.bip);

        time = findViewById(R.id.time);
        stopwatch = findViewById(R.id.stopwatch);
        playtime = findViewById(R.id.playtime);
        edittime = findViewById(R.id.edittime);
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


        // Навигация
        time.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mp.start();
                Intent intent = new Intent(Timer.this, Time.class);
                startActivity(intent);
            }
        });

        stopwatch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mp.start();
                Intent intent = new Intent(Timer.this, StopWatch.class);
                startActivity(intent);
            }
        });

        playtime.setOnClickListener(v -> {
            mp.start(); // звук кнопки


            // 2. Управление таймером
            if (isRunning) {
                pauseTimer();
            } else {
                if (remainingTimeMillis <= 0) {
                    Toast.makeText(this, "Сначала установите время", Toast.LENGTH_SHORT).show();
                } else {
                    startTimer();
                }
            }
        });

        edittime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mp.start();
                showEditTimeDialog();
            }
        });

        typenumber.setOnClickListener(v -> {
            mp.start();
            displayType = (displayType + 1) % 2;
            updateTimeText(remainingTimeMillis);
        });

        updateTimeText(remainingTimeMillis);
    }

    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (remainingTimeMillis > 0 && isRunning) {
                remainingTimeMillis -= tickDelay;
                if (remainingTimeMillis < 0) remainingTimeMillis = 0;
                updateTimeText(remainingTimeMillis);

                handler.postDelayed(this, tickDelay);
            } else {
                isRunning = false;
                updateTimeText(0);
                playtime.setText("▶");

                if (bip != null) {
                    bip.seekTo(0);
                    bip.start();

                    // остановить через 5 секунд
                    handler.postDelayed(() -> {
                        if (bip.isPlaying()) {
                            bip.pause();
                            bip.seekTo(0);
                        }
                    }, 5000);
                }
            }
        }
    };

    private void startTimer() {
        if (remainingTimeMillis <= 0) {
            Toast.makeText(this, "Сначала установите время", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!isRunning) {
            isRunning = true;
            playtime.setText("⏸");
            handler.post(timerRunnable);
        }
    }

    private void pauseTimer() {
        isRunning = false;
        playtime.setText("▶");
        handler.removeCallbacks(timerRunnable);
    }


    private void showEditTimeDialog() {
        pauseTimer();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.simple_editable_list_item, null);
        EditText editText = dialogView.findViewById(R.id.editTextItem);

        editText.setText("ЧЧ:ММ:СС");
        editText.setSelection(0);
        editText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        editText.addTextChangedListener(new android.text.TextWatcher() {
            private boolean isEditing = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (isEditing) return;
                isEditing = true;

                String digits = s.toString().replaceAll("\\D", "");
                StringBuilder masked = new StringBuilder("ЧЧ:ММ:СС");

                for (int i = 0; i < digits.length() && i < 6; i++) {
                    switch (i) {
                        case 0:
                            masked.setCharAt(0, digits.charAt(i));
                            break;
                        case 1:
                            masked.setCharAt(1, digits.charAt(i));
                            break;
                        case 2:
                            masked.setCharAt(3, digits.charAt(i));
                            break;
                        case 3:
                            masked.setCharAt(4, digits.charAt(i));
                            break;
                        case 4:
                            masked.setCharAt(6, digits.charAt(i));
                            break;
                        case 5:
                            masked.setCharAt(7, digits.charAt(i));
                            break;
                    }
                }

                editText.setText(masked.toString());
                int pos = Math.min(digits.length(), 6);
                switch (pos) {
                    case 0:
                        editText.setSelection(0);
                        break;
                    case 1:
                        editText.setSelection(1);
                        break;
                    case 2:
                        editText.setSelection(3);
                        break;
                    case 3:
                        editText.setSelection(4);
                        break;
                    case 4:
                        editText.setSelection(6);
                        break;
                    case 5:
                        editText.setSelection(7);
                        break;
                    case 6:
                        editText.setSelection(8);
                        break;
                }

                isEditing = false;
            }
        });

        builder.setTitle("Введите время:")
                .setView(dialogView)
                .setPositiveButton("ОК", (dialog, which) -> {
                    String input = editText.getText().toString().replaceAll("Ч|М|С", "0");
                    if (isValidTime(input)) {
                        remainingTimeMillis = parseTimeInput(input);
                        updateTimeText(remainingTimeMillis);
                    } else {
                        Toast.makeText(this, "Неверный формат времени", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private boolean isValidTime(String input) {
        if (!input.matches("^\\d{2}:\\d{2}:\\d{2}$")) return false;
        String[] parts = input.split(":");
        int hh = Integer.parseInt(parts[0]);
        int mm = Integer.parseInt(parts[1]);
        int ss = Integer.parseInt(parts[2]);
        return (hh >= 0 && hh <= 99) && (mm >= 0 && mm < 60) && (ss >= 0 && ss < 60);
    }

    private long parseTimeInput(String timeStr) {
        try {
            String[] parts = timeStr.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            int seconds = Integer.parseInt(parts[2]);
            return hours * 3600_000L + minutes * 60_000L + seconds * 1000L;
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateTimeText(long millis) {
        int hours = (int) (millis / 3600_000);
        int minutes = (int) ((millis % 3600_000) / 60_000);
        int seconds = (int) ((millis % 60_000) / 1000);
        int ms = (int) (millis % 1000);

        String formatted = String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, ms);

        if (displayType == 0) {
            timeTextView.setVisibility(View.VISIBLE);
            digitalClockLayout.setVisibility(View.GONE);
            timeTextView.setText(formatted);
        } else {
            timeTextView.setVisibility(View.GONE);
            digitalClockLayout.setVisibility(View.VISIBLE);
            digitalClockLayout.removeAllViews();

            for (char c : formatted.toCharArray()) {
                if (c == ':') {
                    ImageView sep = new ImageView(this);
                    int resId = getResources().getIdentifier("twotood", "drawable", getPackageName());
                    if (resId != 0) sep.setImageResource(resId);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dpToPx(20), dpToPx(80));
                    lp.setMargins(dpToPx(2), 0, dpToPx(2), 0);
                    lp.gravity = Gravity.CENTER_VERTICAL;
                    sep.setLayoutParams(lp);
                    sep.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    digitalClockLayout.addView(sep);
                } else if (c == '.') {
                    // точка снизу цифр
                    LinearLayout dotContainer = new LinearLayout(this);
                    dotContainer.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(dpToPx(40), dpToPx(80));
                    dotContainer.setLayoutParams(containerParams);
                    dotContainer.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

                    ImageView dot = new ImageView(this);
                    int resId = getResources().getIdentifier("tood", "drawable", getPackageName());
                    if (resId != 0) dot.setImageResource(resId);
                    LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dpToPx(12), dpToPx(12));
                    dotParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                    dot.setLayoutParams(dotParams);
                    dotContainer.addView(dot);

                    digitalClockLayout.addView(dotContainer);
                } else if (Character.isDigit(c)) {
                    ImageView digit = new ImageView(this);
                    int resId = getResources().getIdentifier("digit_" + c, "drawable", getPackageName());
                    if (resId != 0) digit.setImageResource(resId);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dpToPx(40), dpToPx(80));
                    lp.setMargins(dpToPx(2), 0, dpToPx(2), 0);
                    lp.gravity = Gravity.CENTER_VERTICAL;
                    digit.setLayoutParams(lp);
                    digit.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    digitalClockLayout.addView(digit);
                }
            }
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onPause() {
        super.onPause();
        pauseTimer();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        mp.start();
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
    }

}
