package com.deirhublink.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    private SharedPreferences prefs;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // تحميل Layout الـ Fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        prefs = requireActivity().getSharedPreferences("DeirHubPrefs", Context.MODE_PRIVATE);

        // عرض اسم المستخدم في رسالة الترحيب
        TextView tvWelcome = view.findViewById(R.id.tvWelcome);
        String userName = prefs.getString("current_name", "");
        if (!userName.isEmpty()) {
            tvWelcome.setText("مرحباً " + userName + "!");
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // تحديث رسالة الترحيب عند العودة للصفحة
        View view = getView();
        if (view != null) {
            TextView tvWelcome = view.findViewById(R.id.tvWelcome);
            String userName = prefs.getString("current_name", "");
            if (!userName.isEmpty()) {
                tvWelcome.setText("مرحباً " + userName + "!");
            }
        }
    }
}
