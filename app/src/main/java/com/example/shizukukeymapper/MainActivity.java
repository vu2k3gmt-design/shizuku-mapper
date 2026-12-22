package com.example.shizukukeymapper;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {
    private static IRemoteService shizukuService;

    private TextView pillOverlay, pillNotif, pillPin, pillShizuku;
    private TextView tabGame, tabConfig, tabDisplay, tabSettings;
    private FrameLayout contentContainer;
    private int currentTab = 3; // Mặc định mở Cài đặt như ảnh
    private int cursorSize = 70;

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder binder) {
            shizukuService = IRemoteService.Stub.asInterface(binder);
            runOnUiThread(() -> {
                toast("Shizuku Service: ĐÃ KẾT NỐI");
                refreshPermissions();
            });
        }
        @Override
        public void onServiceDisconnected(ComponentName name) {
            shizukuService = null;
            runOnUiThread(() -> refreshPermissions());
        }
    };

    private final Shizuku.OnRequestPermissionResultListener permissionListener =
        (requestCode, grantResult) -> {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                bindShizukuService();
            }
            refreshPermissions();
        };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Shizuku.addRequestPermissionResultListener(permissionListener);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F5F5F7"));
        root.setPadding(28, 36, 28, 0);

        // 1. Header: Logo + Tên + Menu
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, 24);

        TextView logo = new TextView(this);
        logo.setText("⚙️");
        logo.setTextSize(26);
        logo.setGravity(Gravity.CENTER);
        GradientDrawable logoBg = roundedBg(Color.WHITE, 50, Color.parseColor("#DDDDDD"), 2);
        logo.setBackground(logoBg);
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(90, 90);
        logoLp.setMargins(0, 0, 20, 0);
        header.addView(logo, logoLp);

        TextView title = new TextView(this);
        title.setText("SHIZUKU ENGINE");
        title.setTextColor(Color.parseColor("#111111"));
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView menu = new TextView(this);
        menu.setText("☰");
        menu.setTextColor(Color.parseColor("#222222"));
        menu.setTextSize(24);
        header.addView(menu);
        root.addView(header);

        // 2. Thẻ Bản quyền & Quyền
        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(LinearLayout.HORIZONTAL);
        statusCard.setBackground(roundedBg(Color.WHITE, 28, Color.parseColor("#E0E0E0"), 2));
        statusCard.setPadding(24, 20, 24, 20);

        // Cột trái
        LinearLayout leftCol = new LinearLayout(this);
        leftCol.setOrientation(LinearLayout.VERTICAL);
        leftCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        leftCol.setPadding(0, 0, 16, 0);

        TextView tvLicLabel = smallLabel("Bản quyền");
        TextView tvLicVal = new TextView(this);
        tvLicVal.setText("Đã kích hoạt");
        tvLicVal.setTextColor(Color.parseColor("#4CAF50"));
        tvLicVal.setTypeface(Typeface.DEFAULT_BOLD);
        tvLicVal.setTextSize(14);
        tvLicVal.setPadding(0, 6, 0, 14);

        TextView pillDevice = makePill("⌨️ + 🖱️ Không kết nối", Color.parseColor("#9E9E9E"), Color.WHITE);
        pillDevice.setTextSize(11);
        pillDevice.setPadding(24, 14, 24, 14);

        leftCol.addView(tvLicLabel);
        leftCol.addView(tvLicVal);
        leftCol.addView(pillDevice);
        statusCard.addView(leftCol);

        // Cột phải
        LinearLayout rightCol = new LinearLayout(this);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        rightCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        rightCol.setPadding(16, 0, 0, 0);

        rightCol.addView(smallLabel("Quyền"));

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        pillOverlay = makePill("LỚP PHỦ", Color.parseColor("#9E9E9E"), Color.WHITE);
        pillNotif = makePill("THÔNG BÁO", Color.parseColor("#9E9E9E"), Color.WHITE);
        row1.addView(pillOverlay, pillLp());
        row1.addView(pillNotif, pillLp());
        rightCol.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        pillPin = makePill("PIN", Color.parseColor("#9E9E9E"), Color.WHITE);
        pillShizuku = makePill("SHIZUKU", Color.parseColor("#9E9E9E"), Color.WHITE);
        row2.addView(pillPin, pillLp());
        row2.addView(pillShizuku, pillLp());
        rightCol.addView(row2);

        statusCard.addView(rightCol);
        root.addView(statusCard);

        // Sự kiện bấm các Pill quyền
        pillOverlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } else {
                startService(new Intent(this, OverlayService.class));
                toast("Đã bật con trỏ nổi!");
            }
        });

        pillNotif.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
            } else {
                toast("Thông báo đã sẵn sàng");
            }
        });

        pillPin.setOnClickListener(v -> toast("Tính năng PIN đang phát triển"));

        pillShizuku.setOnClickListener(v -> checkAndRequestShizuku());

        // 3. Thanh 4 Tab
        LinearLayout tabBar = new LinearLayout(this);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setPadding(0, 28, 0, 16);

        tabGame = makeTab("🎮 Game");
        tabConfig = makeTab("⇄ Cấu hình");
        tabDisplay = makeTab("⛶ Hiển thị");
        tabSettings = makeTab("⚙ Cài đặt");

        tabBar.addView(tabGame, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        tabBar.addView(tabConfig, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        tabBar.addView(tabDisplay, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        tabBar.addView(tabSettings, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(tabBar);

        tabGame.setOnClickListener(v -> switchTab(0));
        tabConfig.setOnClickListener(v -> switchTab(1));
        tabDisplay.setOnClickListener(v -> switchTab(2));
        tabSettings.setOnClickListener(v -> switchTab(3));

        // 4. Nội dung Tab
        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        contentContainer = new FrameLayout(this);
        scroll.addView(contentContainer);
        root.addView(scroll);

        setContentView(root);
        switchTab(currentTab);

        if (Shizuku.pingBinder()) {
            checkAndRequestShizuku();
        }
        refreshPermissions();
    }

    private void switchTab(int index) {
        currentTab = index;
        tabGame.setTextColor(index == 0 ? Color.BLACK : Color.parseColor("#777777"));
        tabConfig.setTextColor(index == 1 ? Color.BLACK : Color.parseColor("#777777"));
        tabDisplay.setTextColor(index == 2 ? Color.BLACK : Color.parseColor("#777777"));
        tabSettings.setTextColor(index == 3 ? Color.BLACK : Color.parseColor("#777777"));

        tabGame.setPaintFlags(index == 0 ? 8 : 0);
        tabConfig.setPaintFlags(index == 1 ? 8 : 0);
        tabDisplay.setPaintFlags(index == 2 ? 8 : 0);
        tabSettings.setPaintFlags(index == 3 ? 8 : 0);

        contentContainer.removeAllViews();
        if (index == 3) {
            contentContainer.addView(buildSettingsView());
        } else {
            contentContainer.addView(buildEmptyGameView(index));
        }
    }

    private View buildEmptyGameView(int index) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, 12, 0, 24);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        String titleStr = index == 0 ? "Game" : (index == 1 ? "Cấu hình" : "Hiển thị");
        TextView tvTitle = new TextView(this);
        tvTitle.setText(titleStr);
        tvTitle.setTextSize(18);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(Color.BLACK);
        topRow.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        TextView btnAdd = makePill("+ Thêm Game", Color.parseColor("#757575"), Color.WHITE);
        btnAdd.setPadding(32, 18, 32, 18);
        btnAdd.setOnClickListener(v -> toast("Chức năng thêm game sẽ làm ở bước sau"));
        topRow.addView(btnAdd);
        box.addView(topRow);

        TextView empty = new TextView(this);
        empty.setText("Chưa có game nào ở đây");
        empty.setTextColor(Color.parseColor("#777777"));
        empty.setTextSize(15);
        empty.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 700);
        empty.setLayoutParams(lp);
        box.addView(empty);

        return box;
    }

    private View buildSettingsView() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, 12, 0, 40);

        TextView head = new TextView(this);
        head.setText("Cài đặt");
        head.setTextSize(18);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setTextColor(Color.BLACK);
        head.setPadding(0, 0, 0, 20);
        box.addView(head);

        // Giao diện
        box.addView(sectionTitle("Giao diện"));
        RadioGroup rgTheme = new RadioGroup(this);
        rgTheme.setOrientation(RadioGroup.HORIZONTAL);
        rgTheme.addView(makeRadio("Theo hệ thống", true));
        rgTheme.addView(makeRadio("Tối", false));
        rgTheme.addView(makeRadio("Sáng", false));
        box.addView(rgTheme);
        box.addView(divider());

        // Hướng màn hình
        box.addView(sectionTitle("Hướng màn hình"));
        RadioGroup rgOrient = new RadioGroup(this);
        rgOrient.setOrientation(RadioGroup.HORIZONTAL);
        rgOrient.addView(makeRadio("Theo hệ thống", true));
        rgOrient.addView(makeRadio("Dọc", false));
        rgOrient.addView(makeRadio("Ngang", false));
        box.addView(rgOrient);
        box.addView(divider());

        // Ngôn ngữ
        box.addView(sectionTitle("Ngôn ngữ"));
        RadioGroup rgLang1 = new RadioGroup(this);
        rgLang1.setOrientation(RadioGroup.HORIZONTAL);
        rgLang1.addView(makeRadio("Theo hệ thống", true));
        box.addView(rgLang1);

        RadioGroup rgLang2 = new RadioGroup(this);
        rgLang2.setOrientation(RadioGroup.HORIZONTAL);
        rgLang2.addView(makeRadio("Tiếng Việt", false));
        rgLang2.addView(makeRadio("English", false));
        rgLang2.addView(makeRadio("Português", false));
        box.addView(rgLang2);

        RadioGroup rgLang3 = new RadioGroup(this);
        rgLang3.setOrientation(RadioGroup.HORIZONTAL);
        rgLang3.addView(makeRadio("Indonesia", false));
        rgLang3.addView(makeRadio("Español", false));
        rgLang3.addView(makeRadio("ไทย", false));
        box.addView(rgLang3);
        box.addView(divider());

        // Con trỏ
        box.addView(sectionTitle("Con trỏ"));
        LinearLayout cursorRow = new LinearLayout(this);
        cursorRow.setOrientation(LinearLayout.HORIZONTAL);
        cursorRow.setGravity(Gravity.CENTER_VERTICAL);
        cursorRow.setPadding(0, 12, 0, 24);

        TextView btnMinus = makePill("-", Color.parseColor("#616161"), Color.WHITE);
        TextView btnPlus = makePill("+", Color.parseColor("#616161"), Color.WHITE);
        TextView tvSize = new TextView(this);
        tvSize.setText("Kích thước con trỏ: " + cursorSize + " px");
        tvSize.setTextColor(Color.BLACK);
        tvSize.setTextSize(15);
        tvSize.setPadding(28, 0, 0, 0);

        btnMinus.setOnClickListener(v -> {
            if (cursorSize > 30) cursorSize -= 10;
            tvSize.setText("Kích thước con trỏ: " + cursorSize + " px");
        });
        btnPlus.setOnClickListener(v -> {
            cursorSize += 10;
            tvSize.setText("Kích thước con trỏ: " + cursorSize + " px");
        });

        LinearLayout.LayoutParams pillBtnLp = new LinearLayout.LayoutParams(110, 90);
        pillBtnLp.setMargins(0, 0, 16, 0);
        cursorRow.addView(btnMinus, pillBtnLp);
        cursorRow.addView(btnPlus, pillBtnLp);
        cursorRow.addView(tvSize);
        box.addView(cursorRow);
        box.addView(divider());

        // Các Switch
        box.addView(makeSwitchRow("Chế độ hiệu năng", false));
        box.addView(divider());
        box.addView(makeSwitchRow("Stream mode", false));
        box.addView(divider());
        box.addView(makeSwitchRow("Tương thích cảm ứng", true));
        box.addView(divider());
        box.addView(makeSwitchRow("Chế độ debug", false));

        TextView desc = new TextView(this);
        desc.setText("Nếu bạn gặp lỗi trong quá trình sử dụng app, hãy bật chế độ debug và tái hiện lỗi đó. Sau đó, xuất và gửi file debug cho chúng tôi kèm hình ảnh lỗi.");
        desc.setTextColor(Color.parseColor("#333333"));
        desc.setTextSize(13);
        desc.setPadding(0, 12, 0, 0);
        box.addView(desc);

        return box;
    }

    private void refreshPermissions() {
        boolean hasOverlay = Settings.canDrawOverlays(this);
        boolean hasNotif = Build.VERSION.SDK_INT < 33 ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;
        boolean hasShizuku = Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;

        setPillState(pillOverlay, hasOverlay);
        setPillState(pillNotif, hasNotif);
        setPillState(pillShizuku, hasShizuku);
    }

    private void setPillState(TextView pill, boolean granted) {
        GradientDrawable bg = (GradientDrawable) pill.getBackground();
        bg.setColor(granted ? Color.parseColor("#4CAF50") : Color.parseColor("#9E9E9E"));
    }

    private void checkAndRequestShizuku() {
        if (!Shizuku.pingBinder()) {
            toast("Shizuku chưa chạy! Hãy mở app Shizuku trước.");
            return;
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPermissions();
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        super.onDestroy();
    }

    // --- Helper UI ---
    private TextView smallLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(12);
        tv.setTextColor(Color.parseColor("#666666"));
        return tv;
    } 
    private TextView makePill(String text, int bgColor, int textColor) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(textColor);
        tv.setTextSize(12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(20, 16, 20, 16);
        tv.setBackground(roundedBg(bgColor, 50, 0, 0));
        return tv;
    }

    private LinearLayout.LayoutParams pillLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.setMargins(6, 6, 6, 6);
        return lp;
    }

    private GradientDrawable roundedBg(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        if (strokeWidth > 0) d.setStroke(strokeWidth, strokeColor);
        return d;
    }

    private TextView makeTab(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private TextView sectionTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(16);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.BLACK);
        tv.setPadding(0, 12, 0, 12);
        return tv;
    }

    private RadioButton makeRadio(String text, boolean checked) {
        RadioButton rb = new RadioButton(this);
        rb.setText(text);
        rb.setTextColor(Color.BLACK);
        rb.setTextSize(14);
        rb.setChecked(checked);
        return rb;
    }

    private View divider() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2));
        v.setBackgroundColor(Color.parseColor("#E0E0E0"));
        return v;
    }

    private LinearLayout makeSwitchRow(String title, boolean checked) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 18, 0, 18);

        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(16);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.BLACK);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Switch sw = new Switch(this);
        sw.setChecked(checked);
        row.addView(sw);
        return row;
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
