package com.deirhublink.app;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private CheckBox cbRemember;
    private SharedPreferences prefs;
    private ProgressDialog loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoSignup = findViewById(R.id.tvGoSignup);

        // لو المستخدم ضغط "تذكرني" قبل كذا، نحط الإيميل تلقائياً
        String savedEmail = prefs.getString("saved_email", "");
        if (!savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
            cbRemember.setChecked(true);
        }

        btnLogin.setOnClickListener(v -> doLogin());

        tvGoSignup.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignupActivity.class)));
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // تحقق بسيط من الإدخال
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من البريد الإلكتروني
        if (!email.contains("@") || !email.contains(".")) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }

        // إظهار Loading
        loadingDialog = new ProgressDialog(this);
        loadingDialog.setMessage("جاري تسجيل الدخول...");
        loadingDialog.setCancelable(false);
        loadingDialog.show();

        // تأخير بسيط 1 ثانية (محاكاة)
        new Handler().postDelayed(() -> {
            // إخفاء Loading
            if (loadingDialog != null && loadingDialog.isShowing()) {
                loadingDialog.dismiss();
            }

            // البحث عن الحساب في SharedPreferences
            String usersJson = prefs.getString("users", "");
            boolean found = false;

            try {
                JSONArray usersArray = new JSONArray(usersJson);
                for (int i = 0; i < usersArray.length(); i++) {
                    if (usersArray.getJSONObject(i).getString("email").equals(email)
                            && usersArray.getJSONObject(i).getString("password").equals(password)) {
                        found = true;
                        // حفظ بيانات المستخدم الحالي
                        prefs.edit()
                                .putString("current_email", email)
                                .putString("current_name", usersArray.getJSONObject(i).getString("fullName"))
                                .putString("current_phone", usersArray.getJSONObject(i).getString("phone"))
                                .putBoolean("is_logged_in", true)
                                .apply();

                        // حفظ الإيميل إذا ضغط "تذكرني"
                        if (cbRemember.isChecked()) {
                            prefs.edit().putString("saved_email", email).apply();
                        } else {
                            prefs.edit().remove("saved_email").apply();
                        }

                        Toast.makeText(this, R.string.success_login, Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                        finish();
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (!found) {
                Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();
            }
        }, 1000);
    }
}
