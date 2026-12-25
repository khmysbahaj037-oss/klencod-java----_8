package com.my.istighfar;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import java.util.Random;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private View overlayView;
    private int count = 0;
    private final int TARGET = 10;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Random random = new Random();

    @Override
    public void onCreate() {
        super.onCreate();
        startForegroundNotification();
        scheduleNextPopup();
    }

    private void startForegroundNotification() {
        String channelId = "istighfar_channel";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                channelId, "خدمة الاستغفار", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
        Notification notification = new Notification.Builder(this, channelId)
            .setContentTitle("مسبحة الاستغفار")
            .setContentText("التطبيق يعمل في الخلفية لتذكيرك بالاستغفار")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build();
        startForeground(1, notification);
    }

    private void scheduleNextPopup() {
        int delay = (10 + random.nextInt(11)) * 1000;
        handler.postDelayed(this::showOverlay, delay);
    }

    private void showOverlay() {
        if (overlayView != null) return;
        count = 0;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null);

        int layoutFlag = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;

        Button btnCount = overlayView.findViewById(R.id.btnCount);
        btnCount.setText("0 / " + TARGET);
        btnCount.setOnClickListener(v -> {
            count++;
            btnCount.setText(count + " / " + TARGET);
            if (count >= TARGET) {
                removeOverlay();
                scheduleNextPopup();
            }
        });

        windowManager.addView(overlayView, params);
    }

    private void removeOverlay() {
        if (overlayView != null && windowManager != null) {
            windowManager.removeView(overlayView);
            overlayView = null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        removeOverlay();
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
