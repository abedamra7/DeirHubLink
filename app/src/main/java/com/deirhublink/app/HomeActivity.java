package com.deirhublink.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class HomeActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        prefs = getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        // تحميل الـ Fragment الرئيسي (الصفحة الرئيسية)
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        // إعداد ألوان الشريط السفلي - الرئيسية نشطة
        setupBottomNavActive("home");

        // التنقل لملف الشخصي
        View navProfile = findViewById(R.id.navProfile);
        if (navProfile != null) {
            navProfile.setOnClickListener(v ->
                    startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));
        }

        // زر الحجوزات
        View navBookings = findViewById(R.id.navBookings);
        if (navBookings != null) {
            navBookings.setOnClickListener(v ->
                    Toast.makeText(this, R.string.under_development, Toast.LENGTH_SHORT).show());
        }

        // زر المفضلة
        View navFavorites = findViewById(R.id.navFavorites);
        if (navFavorites != null) {
            navFavorites.setOnClickListener(v ->
                    Toast.makeText(this, R.string.under_development, Toast.LENGTH_SHORT).show());
        }
    }

    // دالة لتحميل Fragment داخل الـ Activity
    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragmentContainer, fragment);
        fragmentTransaction.commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupBottomNavActive("home");
    }

    // دالة لتلوين أيقونة الرئيسية فقط (الباقي رمادي)
    private void setupBottomNavActive(String activeTab) {
        int purple = ContextCompat.getColor(this, R.color.brand_purple);
        int gray = ContextCompat.getColor(this, R.color.text_hint);

        ImageView ivHome = findViewById(R.id.ivNavHome);
        ImageView ivBookings = findViewById(R.id.ivNavBookings);
        TextView tvBookings = findViewById(R.id.tvNavBookings);
        ImageView ivFavorites = findViewById(R.id.ivNavFavorites);
        TextView tvFavorites = findViewById(R.id.tvNavFavorites);
        ImageView ivProfile = findViewById(R.id.ivNavProfile);
        TextView tvProfile = findViewById(R.id.tvNavProfile);

        if (ivHome != null) {
            ivHome.setImageResource(R.drawable.ic_home_active);
            ivHome.setColorFilter(purple);
        }

        if (ivBookings != null) {
            ivBookings.setImageResource(R.drawable.ic_calendar_inactive);
            ivBookings.setColorFilter(gray);
        }
        if (tvBookings != null) {
            tvBookings.setTextColor(gray);
        }

        if (ivFavorites != null) {
            ivFavorites.setImageResource(R.drawable.ic_heart_inactive);
            ivFavorites.setColorFilter(gray);
        }
        if (tvFavorites != null) {
            tvFavorites.setTextColor(gray);
        }

        if (ivProfile != null) {
            ivProfile.setImageResource(R.drawable.ic_person_inactive);
            ivProfile.setColorFilter(gray);
        }
        if (tvProfile != null) {
            tvProfile.setTextColor(gray);
        }
    }
}
