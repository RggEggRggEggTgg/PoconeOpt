package com.poconeopt;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class FloatingOverlayService extends Service {
    private WindowManager manager;
    private View pill;
    private WindowManager.LayoutParams params;
    private final Handler handler = new Handler();
    private TextView reading;
    private int x, y;
    private final Runnable updater = new Runnable() {
        @Override public void run() {
            if (reading != null) {
                int hz = 60;
                try { hz = Math.round(manager.getDefaultDisplay().getRefreshRate()); } catch (Exception ignored) { }
                float temp = 0;
                try {
                    Intent b = registerReceiver(null, new IntentFilterCompat().batteryFilter());
                    if (b != null) temp = b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
                } catch (Exception ignored) { }
                reading.setText(String.format(Locale.US, "BATTERY  %.1f°C", temp));
            }
            handler.postDelayed(this, 1800);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return; }
        manager = (WindowManager)getSystemService(WINDOW_SERVICE);
        buildPill();
        handler.post(updater);
    }

    private void buildPill() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPadding(16, 9, 12, 9);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(13, 28, 49), Color.rgb(35, 24, 67)});
        bg.setCornerRadius(28);
        bg.setStroke(2, Color.rgb(45, 225, 255));
        box.setBackground(bg);
        reading = new TextView(this);
        reading.setText("BATTERY  --°C");
        reading.setTextColor(Color.WHITE);
        reading.setTextSize(10);
        reading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        box.addView(reading);
        TextView close = new TextView(this);
        close.setText("  ×");
        close.setTextColor(Color.rgb(45, 225, 255));
        close.setTextSize(22);
        close.setPadding(8, 0, 0, 0);
        close.setOnClickListener(v -> stopSelf());
        box.addView(close);
        pill = box;

        int type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        params = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = getSharedPreferences("hud_position", MODE_PRIVATE).getInt("x", 18); params.y = getSharedPreferences("hud_position", MODE_PRIVATE).getInt("y", 140);
        reading.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x; startY = params.y;
                    downX = e.getRawX(); downY = e.getRawY();
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(e.getRawX() - downX);
                    params.y = startY + (int)(e.getRawY() - downY);
                    try { manager.updateViewLayout(pill, params); } catch (Exception ignored) { }
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) { getSharedPreferences("hud_position", MODE_PRIVATE).edit().putInt("x", params.x).putInt("y", params.y).apply(); return true; }
                return false;
            }
        });
        manager.addView(pill, params);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) { return START_STICKY; }
    @Override public void onDestroy() {
        handler.removeCallbacks(updater);
        if (manager != null && pill != null) {
            try { manager.removeView(pill); } catch (Exception ignored) { }
        }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent) { return null; }
}
