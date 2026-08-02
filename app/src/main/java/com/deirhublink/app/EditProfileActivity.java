package com.deirhublink.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etEditName, etEditEmail, etEditPassword;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        prefs = getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        etEditName = findViewById(R.id.etEditName);
        etEditEmail = findViewById(R.id.etEditEmail);
        etEditPassword = findViewById(R.id.etEditPassword);
        Button btnSave = findViewById(R.id.btnSaveChanges);
        View ivBack = findViewById(R.id.ivBack);

        // تحميل البيانات الحالية في الحقول
        etEditName.setText(prefs.getString("current_name", ""));
        etEditEmail.setText(prefs.getString("current_email", ""));

        // زر الرجوع
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        }

        // زر حفظ التغييرات
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> doSaveChanges());
        }
    }

    private void doSaveChanges() {
        String newName = etEditName.getText().toString().trim();
        String newEmail = etEditEmail.getText().toString().trim();
        String newPassword = etEditPassword.getText().toString().trim();

        // تحقق بسيط
        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!newEmail.contains("@") || !newEmail.contains(".")) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من عدم تكرار الإيميل (إذا تغير الإيميل)
        String oldEmail = prefs.getString("current_email", "");
        String usersJson = prefs.getString("users", "");

        try {
            JSONArray usersArray = new JSONArray(usersJson);

            // إذا تغير الإيميل، نتحقق أنه غير مستخدم بالفعل
            if (!newEmail.equals(oldEmail)) {
                for (int i = 0; i < usersArray.length(); i++) {
                    if (usersArray.getJSONObject(i).getString("email").equals(newEmail)) {
                        Toast.makeText(this, R.string.error_email_exists, Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
            }

            for (int i = 0; i < usersArray.length(); i++) {
                if (usersArray.getJSONObject(i).getString("email").equals(oldEmail)) {
                    usersArray.getJSONObject(i).put("fullName", newName);
                    usersArray.getJSONObject(i).put("email", newEmail);
                    if (!newPassword.isEmpty()) {
                        usersArray.getJSONObject(i).put("password", newPassword);
                    }
                    break;
                }
            }
            prefs.edit().putString("users", usersArray.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }

        prefs.edit()
                .putString("current_name", newName)
                .putString("current_email", newEmail)
                .apply();

        Toast.makeText(this, R.string.success_save, Toast.LENGTH_SHORT).show();
        finish();
    }
}
