package com.poconeopt;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
final class IntentFilterCompat {
    IntentFilter batteryFilter() { return new IntentFilter(Intent.ACTION_BATTERY_CHANGED); }
}
