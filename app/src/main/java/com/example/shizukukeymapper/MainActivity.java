package com.example.shizukukeymapper;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static IRemoteService shizukuService;
    private TextView statusText;

    // ServiceConnection để nhận kết nối từ Shizuku UserService
    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            shizukuService = IRemoteService.Stub.asInterface(binder);
            updateStatus("Shizuku Service: ĐÃ KẾT NỐI");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            shizukuService = null;
            updateStatus("Shizuku Service: Mất kết nối");
        }
    };

    // Listener để nhận kết quả sau khi người dùng cấp quyền Shizuku
    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (requestCode, grantResult) -> {
            if (grantResult == 0) {
                updateStatus("Đã cấp quyền Shizuku, đang kết nối...");
                bindShizukuService();
            } else {
                updateStatus("Bị từ chối quyền Shizuku");
            }
        };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Shizuku.addRequestPermissionResultListener(permissionListener);

        // Tạo giao diện đơn giản bằng code
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 80, 40, 40);

        statusText = new TextView(this);
        statusText.setText("Chưa kiểm tra Shizuku");
        statusText.setTextSize(16);
        layout.addView(statusText);

        Button btnShizuku = new Button(this);
        btnShizuku.setText("1. Cấp quyền Shizuku & Kết nối");
        btnShizuku.setOnClickListener(v -> checkAndRequestShizuku());
        layout.addView(btnShizuku);

        Button btnAccess = new Button(this);
        btnAccess.setText("2. Mở cài đặt Trợ năng");
        btnAccess.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(btnAccess);

        Button btnTest = new Button(this);
        btnTest.setText("3. Test chạm (500, 800)");
        btnTest.setOnClickListener(v -> injectTap(500f, 800f));
        layout.addView(btnTest);

        setContentView(layout);

        // Kiểm tra xem Shizuku đã chạy chưa
        if (Shizuku.pingBinder()) {
            checkAndRequestShizuku();
        } else {
            updateStatus("Shizuku chưa chạy hoặc chưa cài");
        }
    }

    private void updateStatus(String msg) {
        runOnUiThread(() -> {
            statusText.setText(msg);
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });
    }

    private void checkAndRequestShizuku() {
        if (!Shizuku.pingBinder()) {
            updateStatus("Shizuku chưa chạy! Hãy mở app Shizuku trước.");
            return;
        }
        if (Shizuku.isPreV11()) {
            updateStatus("Shizuku quá cũ");
            return;
        }
        if (Shizuku.checkSelfPermission() == 0) {
            bindShizukuService();
        } else {
            Shizuku.requestPermission(1);
        }
    }

    private void bindShizukuService() {
        ComponentName component = new ComponentName(this, ShizukuInjectService.class);
        Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(component)
            .daemon(false)
            .processNameSuffix("shizuku_service")
            .debuggable(false)
            .version(1);
        Shizuku.bindUserService(args, connection);
        updateStatus("Đang bind Shizuku Service...");
    }

    public static void injectTap(float x, float y) {
        if (shizukuService != null) {
            try {
                shizukuService.injectTouch(2, x, y);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }
}
