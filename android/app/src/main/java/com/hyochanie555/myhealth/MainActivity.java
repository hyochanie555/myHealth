package com.hyochanie555.myhealth;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private static final int SYSTEM_BAR_COLOR = Color.parseColor("#090d16");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        applyDarkSystemBars();

        View contentView = findViewById(android.R.id.content);
        if (contentView != null) {
            contentView.setBackgroundColor(SYSTEM_BAR_COLOR);
            ViewCompat.setOnApplyWindowInsetsListener(contentView, (v, insets) -> {
                Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                );
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                applyDarkSystemBars();
                return WindowInsetsCompat.CONSUMED;
            });
            ViewCompat.requestApplyInsets(contentView);
        }

        // SplashScreen / WebView 초기화 직후 시스템 바 스타일이 덮어써지는 것을 방지
        getWindow().getDecorView().post(this::applyDarkSystemBars);
    }

    @Override
    public void onResume() {
        super.onResume();
        applyDarkSystemBars();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            applyDarkSystemBars();
        }
    }

    @SuppressWarnings("deprecation")
    private void applyDarkSystemBars() {
        Window window = getWindow();
        if (window == null) return;

        window.setStatusBarColor(SYSTEM_BAR_COLOR);
        window.setNavigationBarColor(SYSTEM_BAR_COLOR);

        View decorView = window.getDecorView();
        decorView.setBackgroundColor(SYSTEM_BAR_COLOR);

        // 1) AndroidX WindowInsetsControllerCompat: 어두운 배경 -> 밝은(흰색) 시계·배터리·네비 아이콘
        WindowInsetsControllerCompat compatController =
            WindowCompat.getInsetsController(window, decorView);
        if (compatController != null) {
            compatController.setAppearanceLightStatusBars(false);
            compatController.setAppearanceLightNavigationBars(false);
        }

        // 2) Android 11+ 네이티브 InsetsController로 확실하게 light flags 해제
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController nativeController = window.getInsetsController();
            if (nativeController != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                nativeController.setSystemBarsAppearance(0, mask);
            }
        } else {
            int flags = decorView.getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decorView.setSystemUiVisibility(flags);
        }
    }
}
