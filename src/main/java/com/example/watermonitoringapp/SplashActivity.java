package com.example.watermonitoringapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) { // ВИПРАВЛЕНО: додано onCreate(
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Приховуємо панель заголоку (ActionBar), якщо вона є
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Затримка 2000 мс (2 секунди) і перехід до MainActivity
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Закриваємо SplashActivity
            }
        }, 2000);
    }
}