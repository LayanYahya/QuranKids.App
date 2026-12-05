package com.example.qurankids;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import androidx.appcompat.app.AppCompatDelegate;

public class ThemeHelper {

    private static final String PREFS = "theme_prefs";
    private static final String KEY   = "dark";

    // يطبّق الوضع المحفوظ (الافتراضي: نهاري)
    public static void apply(Context c) {
        boolean dark = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY, false);
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    // يبدّل بين الليلي والنهاري ويحفظ الاختيار
    public static void toggle(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean dark = !sp.getBoolean(KEY, false);
        sp.edit().putBoolean(KEY, dark).apply();
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    // يجبر الصفحة على اتجاه اليمين لليسار حتى لو لغة الجهاز إنجليزية
    public static void forceRtl(Activity a) {
        a.getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    }
}