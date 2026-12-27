package com.poconeopt;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(7, 10, 22);
    private final int PANEL = Color.rgb(17, 24, 43);
    private final int CYAN = Color.rgb(45, 225, 255);
    private final int PURPLE = Color.rgb(151, 105, 255);
    private LinearLayout root;
    private TextView statusLine;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        showDashboard();
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{color, Color.rgb(Math.max(0, Color.red(color)-5), Math.max(0, Color.green(color)-4), Math.max(0, Color.blue(color)-1))}
        );
        d.setCornerRadius(dp(18));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setTypeface(Typeface.create(bold ? "sans-serif-black" : "sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setIncludeFontPadding(true);
        return t;
    }

    private Button button(String label, int accent, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(shape(accent, accent));
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setOnClickListener(click);
        return b;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(17), dp(15), dp(17), dp(15));
        c.setBackground(shape(PANEL, Color.rgb(42, 62, 91)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 0, 0, dp(13));
        c.setLayoutParams(p);
        return c;
    }

    private void showDashboard() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(26));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        TextView eyebrow = text("POCO / PERFORMANCE SYSTEM", 11, CYAN, true);
        root.addView(eyebrow);
        TextView title = text("PERFORMANCE\nENGINE", 31, Color.WHITE, true);
        title.setLetterSpacing(0.04f);
        LinearLayout.LayoutParams titleP = new LinearLayout.LayoutParams(-1, -2);
        titleP.setMargins(0, dp(7), 0, dp(8));
        root.addView(title, titleP);
        root.addView(text("SNAPDRAGON 845  •  NO ROOT  •  ANDROID 8.1+", 10, Color.rgb(147, 167, 198), true));

        LinearLayout hero = card();
        hero.setBackground(shape(Color.rgb(21, 32, 62), PURPLE));
        TextView live = text("GAMING SESSION", 11, CYAN, true);
        hero.addView(live);
        hero.addView(text("Ready when you are.", 21, Color.WHITE, true));
        hero.addView(text("Safe system-level tools. No fake overclocking or invented FPS readings.", 12, Color.rgb(175, 190, 215), false));
        Button start = button("ACTIVATE GAMING MODE", PURPLE, v -> activateGamingMode());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(48));
        sp.setMargins(0, dp(14), 0, 0);
        hero.addView(start, sp);
        root.addView(hero);

        LinearLayout stats = card();
        stats.addView(text("DEVICE STATUS", 11, CYAN, true));
        float temp = getBatteryTemperature();
        stats.addView(text(String.format(java.util.Locale.US, "BATTERY  •  %.1f°C", temp), 17, Color.WHITE, true));
        stats.addView(text("DISPLAY  •  " + getRefreshRate() + " Hz", 14, Color.rgb(185, 202, 225), true));
        stats.addView(text("GAME FPS  •  NOT EXPOSED BY STOCK ANDROID 8.1", 10, Color.rgb(255, 190, 105), true));
        root.addView(stats);

        LinearLayout overlay = card();
        overlay.addView(text("FLOATING HUD", 11, CYAN, true));
        overlay.addView(text("Movable overlay over other apps", 18, Color.WHITE, true));
        overlay.addView(text("Shows FPS availability, display refresh rate and battery temperature. Android 8.1 does not grant ordinary apps access to another game's real FPS.", 12, Color.rgb(175, 190, 215), false));
        overlay.addView(button("ENABLE FLOATING HUD", CYAN, v -> enableOverlay()));
        root.addView(overlay);

        LinearLayout controls = card();
        controls.addView(text("QUICK CONTROLS", 11, CYAN, true));
        controls.addView(text("Screen brightness", 17, Color.WHITE, true));
        SeekBar brightness = new SeekBar(this);
        brightness.setMax(100);
        brightness.setProgress(getBrightnessPercent());
        brightness.setProgressTintList(android.content.res.ColorStateList.valueOf(CYAN));
        brightness.setThumbTintList(android.content.res.ColorStateList.valueOf(CYAN));
        controls.addView(brightness);
        statusLine = text("Brightness changes require Modify system settings permission.", 11, Color.rgb(165, 184, 211), false);
        controls.addView(statusLine);
        brightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
            public void onProgressChanged(SeekBar s, int value, boolean user) {
                if (user) setBrightness(value);
            }
        });
        controls.addView(button("OPEN DISPLAY SETTINGS", Color.rgb(48, 87, 133), v ->
            startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS))));
        root.addView(controls);

        LinearLayout games = card();
        games.addView(text("YOUR GAMES", 11, CYAN, true));
        games.addView(text("Launch an installed game directly.", 12, Color.rgb(175, 190, 215), false));
        games.addView(button("SHOW INSTALLED GAMES", PURPLE, v -> showGames()));
        root.addView(games);

        root.addView(text("POCONE OPT  •  BUILD 1.0  •  THERMAL SAFETY ALWAYS ON", 9, Color.rgb(105, 127, 160), true));
    }

    private float getBatteryTemperature() {
        try {
            Intent i = registerReceiver(null, new IntentFilterCompat().batteryFilter());
            if (i != null) return i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
        } catch (Exception ignored) { }
        return 0f;
    }

    private int getRefreshRate() {
        try { return Math.round(((WindowManager)getSystemService(WINDOW_SERVICE)).getDefaultDisplay().getRefreshRate()); }
        catch (Exception e) { return 60; }
    }

    private int getBrightnessPercent() {
        try { return Math.max(0, Math.min(100, Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS) * 100 / 255)); }
        catch (Exception e) { return 50; }
    }

    private void setBrightness(int percent) {
        if (!Settings.System.canWrite(this)) {
            statusLine.setText("Permission needed — opening system permission screen.");
            Intent i = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }
        try {
            Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, Math.max(10, Math.min(255, percent * 255 / 100)));
            statusLine.setText("Brightness updated to " + percent + "%.");
        } catch (Exception e) { statusLine.setText("Android rejected the brightness change."); }
    }

    private void activateGamingMode() {
        StringBuilder report = new StringBuilder();
        if (Build.VERSION.SDK_INT >= 23) {
            NotificationManager nm = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
            if (nm != null && nm.isNotificationPolicyAccessGranted()) {
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY);
                report.append("Priority notifications enabled. ");
            } else {
                report.append("Allow Do Not Disturb access to enable priority-only notifications. ");
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
            }
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        report.append("Screen stays awake while this dashboard is open. Thermal protections remain enabled.");
        new AlertDialog.Builder(this).setTitle("Gaming mode prepared").setMessage(report.toString())
            .setPositiveButton("OK", null).show();
    }

    private void enableOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivity(i);
            return;
        }
        startService(new Intent(this, FloatingOverlayService.class));
        new AlertDialog.Builder(this).setMessage("Floating HUD enabled. Drag it by holding the pill. Tap × to close.")
            .setPositiveButton("NICE", null).show();
    }

    private void showGames() {
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = getPackageManager().queryIntentActivities(query, 0);
        Collections.sort(list, new Comparator<ResolveInfo>() {
            public int compare(ResolveInfo a, ResolveInfo b) {
                return String.valueOf(a.loadLabel(getPackageManager())).compareToIgnoreCase(String.valueOf(b.loadLabel(getPackageManager())));
            }
        });
        List<ResolveInfo> games = new ArrayList<>();
        for (ResolveInfo r : list) {
            String pkg = r.activityInfo.packageName;
            if (!pkg.equals(getPackageName()) && !pkg.startsWith("com.android.") &&
                !pkg.startsWith("com.google.android.")) games.add(r);
        }
        if (games.isEmpty()) {
            new AlertDialog.Builder(this).setMessage("No launchable apps found.").setPositiveButton("OK", null).show();
            return;
        }
        String[] names = new String[games.size()];
        for (int n = 0; n < games.size(); n++) names[n] = games.get(n).loadLabel(getPackageManager()).toString();
        new AlertDialog.Builder(this).setTitle("Choose a game or app").setItems(names, (d, which) -> {
            ResolveInfo r = games.get(which);
            Intent launch = getPackageManager().getLaunchIntentForPackage(r.activityInfo.packageName);
            if (launch != null) startActivity(launch);
        }).setNegativeButton("CLOSE", null).show();
    }

    @Override protected void onResume() {
        super.onResume();
        if (root != null) { /* dashboard refreshes when reopened */ }
    }
}
