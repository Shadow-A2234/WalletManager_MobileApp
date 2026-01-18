package com.abdixamin.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Sembunyikan ActionBar di halaman Splash
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Delay selama 2 detik sebelum pindah halaman
        new Handler().postDelayed(() -> {
            SharedPreferences pref = getSharedPreferences("USER_SESSION", MODE_PRIVATE);
            boolean isLoggedIn = pref.getBoolean("is_logged_in", false);

            Intent intent;
            if (isLoggedIn) {
                // Jika sudah login, langsung ke Dashboard
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // Jika belum, ke halaman Login
                intent = new Intent(SplashActivity.this, LoginActivity.class);
            }

            startActivity(intent);
            finish(); // Tutup SplashActivity agar tidak bisa di-back
        }, 2000); // 2000 ms = 2 detik
    }
}