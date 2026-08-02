package com.deirhublink.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        prefs = getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        View btnStart = findViewById(R.id.btnStart);
        View btnLogin = findViewById(R.id.btnLogin);

        btnStart.setOnClickListener(v ->
                startActivity(new Intent(SplashActivity.this, OnboardingActivity.class)));

        btnLogin.setOnClickListener(v -> {
            // إذا كان هناك جلسة محفوظة، نروح مباشرة للصفحة الرئيسية
            boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);
            if (isLoggedIn) {
                startActivity(new Intent(SplashActivity.this, HomeActivity.class));
            } else {
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            }
        });
    }
}
