package com.deirhublink.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.HashMap;

public class ProfileActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        // تحميل بيانات المستخدم من SharedPreferences
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);

        String userName = prefs.getString("current_name", "");
        String userEmail = prefs.getString("current_email", "");

        if (!userName.isEmpty()) {
            tvProfileName.setText(userName);
        }
        if (!userEmail.isEmpty()) {
            tvProfileEmail.setText(userEmail);
        }

        // إعداد ألوان الشريط السفلي - الملف الشخصي نشط
        setupBottomNavActive("profile");

        // زر تعديل الملف الشخصي
        View ivGoEdit = findViewById(R.id.ivGoEdit);
        if (ivGoEdit != null) {
            ivGoEdit.setOnClickListener(v ->
                    startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class)));
        }

        // زر الرجوع للرئيسية
        View navHome = findViewById(R.id.navHome);
        if (navHome != null) {
            navHome.setOnClickListener(v -> finish());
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

        // إعداد قائمة Profile باستخدام ListView
        setupProfileMenu();

        // زر تسجيل الخروج مع تأكيد
        View btnLogout = findViewById(R.id.btnLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        }
    }

    // إعداد قائمة العناصر باستخدام ListView و SimpleAdapter
    private void setupProfileMenu() {
        ListView lvProfileMenu = findViewById(R.id.lvProfileMenu);

        ArrayList<HashMap<String, String>> menuList = new ArrayList<>();

        // إضافة عناصر القائمة
        String[] titles = {
                getString(R.string.my_bookings),
                getString(R.string.favorites),
                getString(R.string.saved_addresses),
                getString(R.string.contact_methods),
                getString(R.string.notifications),
                getString(R.string.help_support),
                getString(R.string.about_app)
        };

        for (String title : titles) {
            HashMap<String, String> item = new HashMap<>();
            item.put("title", title);
            menuList.add(item);
        }

        // إعداد الـ SimpleAdapter
        SimpleAdapter adapter = new SimpleAdapter(
                this,
                menuList,
                R.layout.item_profile_menu,
                new String[]{"title"},
                new int[]{R.id.tvMenuItemTitle}
        );

        // تعيين الأيقونات يدوياً بعد ربط البيانات
        adapter.setViewBinder((view, data, textRepresentation) -> false);

        lvProfileMenu.setAdapter(adapter);

        // تعيين الأيقونات لكل عنصر بعد الـ adapter
        lvProfileMenu.post(() -> {
            for (int i = 0; i < lvProfileMenu.getChildCount(); i++) {
                View child = lvProfileMenu.getChildAt(i);
                if (child != null) {
                    ImageView ivIcon = child.findViewById(R.id.ivMenuItemIcon);
                    if (ivIcon != null) {
                        int[] icons = {
                                R.drawable.ic_calendar_active,
                                R.drawable.ic_heart_active,
                                R.drawable.ic_place,
                                R.drawable.ic_phone_small,
                                R.drawable.ic_bell,
                                R.drawable.ic_help_outline,
                                R.drawable.ic_info_outline
                        };
                        if (i < icons.length) {
                            ivIcon.setImageResource(icons[i]);
                        }
                    }
                }
            }
        });

        // عند الضغط على عنصر
        lvProfileMenu.setOnItemClickListener((parent, view, position, id) -> {
            String title = menuList.get(position).get("title");
            Toast.makeText(this, title + " — قيد التطوير", Toast.LENGTH_SHORT).show();
        });
    }

    // صندوق تأكيد تسجيل الخروج
    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("تسجيل الخروج")
                .setMessage("هل أنت متأكد من تسجيل الخروج؟")
                .setPositiveButton("نعم", (dialog, which) -> doLogout())
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void doLogout() {
        // مسح بيانات الجلسة
        prefs.edit()
                .remove("current_email")
                .remove("current_name")
                .remove("current_phone")
                .putBoolean("is_logged_in", false)
                .apply();

        Toast.makeText(this, R.string.success_logout, Toast.LENGTH_SHORT).show();

        // الرجوع لصفحة تسجيل الدخول
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // تحديث البيانات لو تم تعديلها
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);

        String userName = prefs.getString("current_name", "");
        String userEmail = prefs.getString("current_email", "");

        if (!userName.isEmpty()) {
            tvProfileName.setText(userName);
        }
        if (!userEmail.isEmpty()) {
            tvProfileEmail.setText(userEmail);
        }

        setupBottomNavActive("profile");
    }

    // دالة لتلوين أيقونة الملف الشخصي فقط (الباقي رمادي)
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
            ivHome.setImageResource(R.drawable.ic_home_inactive);
            ivHome.setColorFilter(gray);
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
            ivProfile.setImageResource(R.drawable.ic_person_active);
            ivProfile.setColorFilter(purple);
        }
        if (tvProfile != null) {
            tvProfile.setTextColor(purple);
            tvProfile.setPaintFlags(tvProfile.getPaintFlags() | android.graphics.Paint.FAKE_BOLD_TEXT_FLAG);
        }
    }
}
