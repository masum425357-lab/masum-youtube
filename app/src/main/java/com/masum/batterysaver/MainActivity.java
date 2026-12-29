package com.masum.batterysaver;

import android.app.Activity;
import android.app.AppOpsManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends Activity {
    private TextView batteryText;
    private LinearLayout appList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 48, 48, 48);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("ব্যাটারি সেভার");
        title.setTextSize(28);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("কোন ব্যবহার বেশি চার্জ খাচ্ছে, তা দেখুন");
        subtitle.setTextSize(15);
        subtitle.setPadding(0, 8, 0, 24);
        root.addView(subtitle);

        batteryText = new TextView(this);
        batteryText.setTextSize(18);
        batteryText.setPadding(0, 0, 0, 24);
        root.addView(batteryText);

        Button refresh = new Button(this);
        refresh.setText("রিফ্রেশ");
        refresh.setOnClickListener(v -> render());
        root.addView(refresh);

        Button access = new Button(this);
        access.setText("অ্যাপ ব্যবহারের অনুমতি");
        access.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        root.addView(access);

        TextView listTitle = new TextView(this);
        listTitle.setText("গত ২৪ ঘণ্টার ব্যবহার");
        listTitle.setTextSize(20);
        listTitle.setTypeface(Typeface.DEFAULT_BOLD);
        listTitle.setPadding(0, 32, 0, 12);
        root.addView(listTitle);

        appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        root.addView(appList);

        setContentView(scroll);
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        BatteryManager bm = (BatteryManager) getSystemService(BATTERY_SERVICE);
        int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        boolean charging = bm.isCharging();

        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int temp = battery == null ? 0 : battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
        int health = battery == null ? 0 : battery.getIntExtra(BatteryManager.EXTRA_HEALTH, 0);

        String healthText;
        switch (health) {
            case BatteryManager.BATTERY_HEALTH_GOOD: healthText = "ভালো"; break;
            case BatteryManager.BATTERY_HEALTH_OVERHEAT: healthText = "অতিরিক্ত গরম"; break;
            case BatteryManager.BATTERY_HEALTH_DEAD: healthText = "সমস্যাযুক্ত"; break;
            default: healthText = "অজানা";
        }

        batteryText.setText("ব্যাটারি: " + level + "%\n" +
                "অবস্থা: " + (charging ? "চার্জ হচ্ছে" : "চার্জে নেই") + "\n" +
                "তাপমাত্রা: " + (temp / 10.0) + "°C\n" +
                "স্বাস্থ্য: " + healthText);

        renderApps();
    }

    private boolean hasUsageAccess() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private void renderApps() {
        appList.removeAllViews();

        if (!hasUsageAccess()) {
            TextView msg = new TextView(this);
            msg.setText("প্রথমে 'অ্যাপ ব্যবহারের অনুমতি' বাটনে চাপ দিন। এরপর কোন অ্যাপ কত সময় চলেছে তা দেখা যাবে।");
            msg.setTextSize(16);
            msg.setPadding(0, 8, 0, 8);
            appList.addView(msg);
            return;
        }

        UsageStatsManager usm = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        long end = System.currentTimeMillis();
        long begin = end - 24L * 60L * 60L * 1000L;
        List<UsageStats> raw = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, begin, end);
        List<UsageStats> stats = new ArrayList<>();
        if (raw != null) {
            for (UsageStats s : raw) {
                if (s.getTotalTimeInForeground() > 0) stats.add(s);
            }
        }
        Collections.sort(stats, (a, b) -> Long.compare(b.getTotalTimeInForeground(), a.getTotalTimeInForeground()));

        int count = Math.min(stats.size(), 20);
        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("গত ২৪ ঘণ্টায় কোনো অ্যাপের ব্যবহার পাওয়া যায়নি।");
            empty.setTextSize(16);
            appList.addView(empty);
            return;
        }

        for (int i = 0; i < count; i++) {
            UsageStats s = stats.get(i);
            String label = s.getPackageName();
            try {
                label = getPackageManager().getApplicationLabel(
                        getPackageManager().getApplicationInfo(s.getPackageName(), 0)).toString();
            } catch (Exception ignored) {}

            long minutes = s.getTotalTimeInForeground() / 60000L;
            String impact;
            int color;
            if (minutes >= 120) {
                impact = "বেশি খরচ";
                color = Color.rgb(198, 40, 40);
            } else if (minutes >= 30) {
                impact = "মাঝারি";
                color = Color.rgb(239, 108, 0);
            } else {
                impact = "কম খরচ";
                color = Color.rgb(46, 125, 50);
            }

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 12, 0, 12);

            TextView name = new TextView(this);
            name.setText(label);
            name.setTextSize(17);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(name);

            TextView detail = new TextView(this);
            detail.setText(formatMinutes(minutes) + " • " + impact);
            detail.setTextSize(15);
            detail.setTextColor(color);
            row.addView(detail);

            appList.addView(row);
            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1));
            divider.setBackgroundColor(Color.rgb(224, 224, 224));
            appList.addView(divider);
        }
    }

    private String formatMinutes(long minutes) {
        if (minutes < 60) return minutes + " মিনিট";
        long h = minutes / 60;
        long m = minutes % 60;
        return h + " ঘণ্টা " + m + " মিনিট";
    }
}
