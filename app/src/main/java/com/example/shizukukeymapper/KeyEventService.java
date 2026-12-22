package com.example.shizukukeymapper;

import android.accessibilityservice.AccessibilityService;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public class KeyEventService extends AccessibilityService {
    public static KeyEventService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    // Sửa lại chữ ký phương thức: protected boolean, không phải public void
    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        int keyCode = event.getKeyCode();
        int action = event.getAction();

        if (keyCode == KeyEvent.KEYCODE_W && action == KeyEvent.ACTION_DOWN) {
            MainActivity.injectTap(500f, 800f);
            return true; // Trả về true để "tiêu thụ" sự kiện phím
        }
        return super.onKeyEvent(event); // Trả về false cho các phím khác
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}
}
