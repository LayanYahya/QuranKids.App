package com.example.qurankids;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.TimeZone;

public class StreakManager {

    private static final String PREFS    = "streak_prefs";
    private static final String KEY_DAY  = "last_day";
    private static final String KEY_STRK = "streak";

    // رقم اليوم بالتوقيت المحلي للجهاز
    private static long today() {
        long now = System.currentTimeMillis();
        return (now + TimeZone.getDefault().getOffset(now)) / 86400000L;
    }

    // نناديها عند إكمال تكرار كامل
    public static void recordCompletion(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long last  = sp.getLong(KEY_DAY, -1);
        int streak = sp.getInt(KEY_STRK, 0);
        long today = today();

        if (last == today) return;                 // سجّل اليوم من قبل
        if (last == today - 1) streak++;           // يوم متتالي
        else streak = 1;                           // بداية جديدة

        sp.edit().putLong(KEY_DAY, today).putInt(KEY_STRK, streak).apply();
    }

    // الأيام المتتالية الحالية (ترجع 0 إذا فاته يوم كامل)
    public static int getStreak(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long last = sp.getLong(KEY_DAY, -1);
        if (last == -1 || today() - last > 1) return 0;
        return sp.getInt(KEY_STRK, 0);
    }

    // الصورة المناسبة لمرحلة الصوص
    public static int getChickDrawable(Context ctx) {

        int s = getStreak(ctx);
        if (s <= 0)  return R.drawable.chick_stage_1;
        if (s == 1)  return R.drawable.chick_stage_2;
        if (s <= 3)  return R.drawable.chick_stage_3;
        if (s <= 6)  return R.drawable.chick_stage_4;
        return R.drawable.chick_stage_5;
    }
}