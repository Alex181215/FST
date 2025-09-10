package com.uggnproduction.fstofficialuggn;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.uggnproduction.fstofficialuggn.R;

public class SplashActivity extends AppCompatActivity {

    private ImageView splashImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        splashImageView = findViewById(R.id.splashImageView);

        // Установим первое изображение
        splashImageView.setImageResource(R.drawable.splash_image_1);

        // Задержка 2 секунды перед сменой картинки
        new Handler().postDelayed(() -> fadeOutFirstImage(), 2000);
    }

    private void fadeOutFirstImage() {
        Animation fadeOut = new AlphaAnimation(1f, 0f);
        fadeOut.setDuration(800); // 0.8 сек
        fadeOut.setFillAfter(true);

        fadeOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) { }

            @Override
            public void onAnimationEnd(Animation animation) {
                // Меняем картинку на вторую и запускаем fadeIn
                splashImageView.setImageResource(R.drawable.splash_image_2);
                fadeInSecondImage();
            }

            @Override
            public void onAnimationRepeat(Animation animation) { }
        });

        splashImageView.startAnimation(fadeOut);
    }

    private void fadeInSecondImage() {
        Animation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(800); // 0.8 сек
        fadeIn.setFillAfter(true);

        splashImageView.startAnimation(fadeIn);

        // Ждём 3 секунды и запускаем MainActivity
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, 3000);
    }
}
