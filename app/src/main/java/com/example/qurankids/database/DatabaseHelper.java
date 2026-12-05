package com.example.qurankids.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "quran_repeat_v3.db";
    private static final int DATABASE_VERSION = 3;

    // أسماء الجداول
    public static final String TABLE_PROGRESS = "progress";
    public static final String TABLE_NOTIFICATION_SETTINGS = "notification_settings";
    public static final String TABLE_SURAH_RANGES = "surah_ranges";
    public static final String TABLE_AYAH_CACHE = "ayah_cache";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // جدول تقدم الحفظ
        String createProgress = "CREATE TABLE " + TABLE_PROGRESS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "surah_id INTEGER NOT NULL, " +
                "verse_number INTEGER NOT NULL, " +
                "repeat_count INTEGER DEFAULT 0, " +
                "last_repeated TEXT, " +
                "UNIQUE(surah_id, verse_number))";
        db.execSQL(createProgress);

        // جدول إعدادات الإشعارات
        String createNotify = "CREATE TABLE " + TABLE_NOTIFICATION_SETTINGS + " (" +
                "id INTEGER PRIMARY KEY CHECK (id=1), " +
                "enabled INTEGER DEFAULT 0, " +
                "hour INTEGER DEFAULT 20, " +
                "minute INTEGER DEFAULT 0)";
        db.execSQL(createNotify);

        // إعدادات الإشعار الافتراضية
        ContentValues notifyValues = new ContentValues();
        notifyValues.put("id", 1);
        notifyValues.put("enabled", 0);
        notifyValues.put("hour", 20);
        notifyValues.put("minute", 0);
        db.insert(TABLE_NOTIFICATION_SETTINGS, null, notifyValues);

        // جدول حفظ النطاقات لكل سورة
        String createRanges = "CREATE TABLE " + TABLE_SURAH_RANGES + " (" +
                "surah_id INTEGER PRIMARY KEY, " +
                "from_ayah INTEGER, " +
                "to_ayah INTEGER, " +
                "repeat_count INTEGER)";
        db.execSQL(createRanges);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATION_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SURAH_RANGES);
        onCreate(db);
    }

    // ========== دوال تقدم الحفظ ==========

    public void updateProgress(int surahId, int verseNumber, int newCount, String timestamp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("repeat_count", newCount);
        values.put("last_repeated", timestamp);

        int rows = db.update(TABLE_PROGRESS, values,
                "surah_id = ? AND verse_number = ?",
                new String[]{String.valueOf(surahId), String.valueOf(verseNumber)});

        if (rows == 0) {
            values.put("surah_id", surahId);
            values.put("verse_number", verseNumber);
            db.insert(TABLE_PROGRESS, null, values);
        }
        db.close();
    }

    public int getProgressCount(int surahId, int verseNumber) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_PROGRESS, new String[]{"repeat_count"},
                "surah_id = ? AND verse_number = ?",
                new String[]{String.valueOf(surahId), String.valueOf(verseNumber)},
                null, null, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    public int getLastAyahForSurah(int surahId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_PROGRESS, new String[]{"verse_number"},
                "surah_id = ?", new String[]{String.valueOf(surahId)},
                null, null, "id DESC", "1");
        int ayah = 0;
        if (cursor.moveToFirst()) {
            ayah = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return ayah;
    }

    public void saveLastRange(int surahId, int from, int to, int repeat) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("surah_id", surahId);
        values.put("from_ayah", from);
        values.put("to_ayah", to);
        values.put("repeat_count", repeat);
        db.replace(TABLE_SURAH_RANGES, null, values);
        db.close();
    }

    public int[] getLastRange(int surahId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_SURAH_RANGES,
                new String[]{"from_ayah", "to_ayah", "repeat_count"},
                "surah_id = ?", new String[]{String.valueOf(surahId)},
                null, null, null);
        if (cursor.moveToFirst()) {
            int[] range = {cursor.getInt(0), cursor.getInt(1), cursor.getInt(2)};
            cursor.close();
            db.close();
            return range;
        }
        cursor.close();
        db.close();
        return null;
    }

    // ========== دوال إعدادات الإشعارات ==========

    public NotificationSettings getNotificationSettings() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTIFICATION_SETTINGS,
                new String[]{"enabled", "hour", "minute"},
                "id = 1", null, null, null, null);
        NotificationSettings settings = new NotificationSettings(false, 20, 0);
        if (cursor.moveToFirst()) {
            settings = new NotificationSettings(
                    cursor.getInt(0) == 1,
                    cursor.getInt(1),
                    cursor.getInt(2)
            );
        }
        cursor.close();
        db.close();
        return settings;
    }

    public void updateNotificationSettings(NotificationSettings settings) {
        saveNotificationSettings(settings.isEnabled(), settings.getHour(), settings.getMinute());
    }

    public void saveNotificationSettings(boolean enabled, int hour, int minute) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("enabled", enabled ? 1 : 0);
        values.put("hour", hour);
        values.put("minute", minute);
        db.update(TABLE_NOTIFICATION_SETTINGS, values, "id = 1", null);
        db.close();
    }
}