package com.deirhublink.app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;

public class SignupActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPhone, etPassword, etConfirmPassword;
    private CheckBox cbTerms;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        prefs = getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        cbTerms = findViewById(R.id.cbTerms);
        Button btnCreateAccount = findViewById(R.id.btnCreateAccount);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        btnCreateAccount.setOnClickListener(v -> doSignup());

        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void doSignup() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // التحقق من الحقول
        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من البريد الإلكتروني
        if (!email.contains("@") || !email.contains(".")) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من رقم الجوال
        if (phone.length() < 9 || !phone.startsWith("05")) {
            Toast.makeText(this, R.string.error_invalid_phone, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من كلمة المرور
        if (password.length() < 6) {
            Toast.makeText(this, R.string.error_password_short, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من تطابق كلمة المرور
        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, R.string.error_password_mismatch, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من الموافقة على الشروط
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, R.string.error_terms_not_accepted, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من عدم تكرار البريد الإلكتروني
        String usersJson = prefs.getString("users", "");
        try {
            JSONArray usersArray = new JSONArray(usersJson);
            for (int i = 0; i < usersArray.length(); i++) {
                if (usersArray.getJSONObject(i).getString("email").equals(email)) {
                    Toast.makeText(this, R.string.error_email_exists, Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // حفظ الحساب الجديد
        try {
            JSONArray usersArray;
            if (usersJson.isEmpty()) {
                usersArray = new JSONArray();
            } else {
                usersArray = new JSONArray(usersJson);
            }

            JSONObject newUser = new JSONObject();
            newUser.put("fullName", fullName);
            newUser.put("email", email);
            newUser.put("phone", phone);
            newUser.put("password", password);
            usersArray.put(newUser);

            prefs.edit().putString("users", usersArray.toString()).apply();

            Toast.makeText(this, R.string.success_signup, Toast.LENGTH_SHORT).show();
            finish();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "حدث خطأ، يرجى المحاولة مرة أخرى", Toast.LENGTH_SHORT).show();
        }
    }
}
