package com.example.shizukukeymapper;

import android.content.Context;
import android.os.RemoteException;
import java.io.IOException;

public class ShizukuInjectService extends IRemoteService.Stub {
    private final Context context;

    // Constructor mặc định (bắt buộc phải có)
    public ShizukuInjectService() {
        this.context = null;
    }

    // Constructor nhận Context (dùng cho Shizuku v13+)
    public ShizukuInjectService(Context context) {
        this.context = context;
    }

    @Override
    public void injectTouch(int action, float x, float y) throws RemoteException {
        try {
            if (action == 2) {
                exec("input tap " + x + " " + y);
            } else if (action == 0) {
                exec("input motionevent DOWN " + x + " " + y);
            } else if (action == 1) {
                exec("input motionevent UP " + x + " " + y);
            }
        } catch (Exception e) {
            throw new RemoteException(e.getMessage());
        }
    }

    @Override
    public void injectKey(int keyCode, int action) throws RemoteException {
        try {
            if (action == 0) {
                exec("input keyevent " + keyCode);
            }
        } catch (Exception e) {
            throw new RemoteException(e.getMessage());
        }
    }

    @Override
    public void destroy() {
        System.exit(0);
    }

    private void exec(String cmd) throws IOException, InterruptedException {
        Process p = Runtime.getRuntime().exec(new String[]{"sh", "-c", cmd});
        p.waitFor();
    }
}
