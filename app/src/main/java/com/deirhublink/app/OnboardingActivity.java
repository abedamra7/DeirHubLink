package com.deirhublink.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class OnboardingActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        prefs = getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        Button btnNext = findViewById(R.id.btnNext);
        TextView tvSkip = findViewById(R.id.tvSkip);

        btnNext.setOnClickListener(v -> goToNext());

        tvSkip.setOnClickListener(v -> goToNext());
    }

    private void goToNext() {
        // إذا كان هناك جلسة محفوظة، نروح مباشرة للصفحة الرئيسية
        boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);
        if (isLoggedIn) {
            startActivity(new Intent(OnboardingActivity.this, HomeActivity.class));
        } else {
            startActivity(new Intent(OnboardingActivity.this, LoginActivity.class));
        }
        finish();
    }
}
