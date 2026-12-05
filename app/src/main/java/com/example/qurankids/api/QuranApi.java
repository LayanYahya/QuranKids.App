package com.example.qurankids.api;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageLoader;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import android.graphics.Bitmap;
import androidx.collection.LruCache;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class QuranApi {

    private static final String BASE_URL = "https://api.alquran.cloud/v1/";
    private RequestQueue queue;
    private ImageLoader imageLoader;

    public QuranApi(Context context) {
        queue = Volley.newRequestQueue(context);
        imageLoader = new ImageLoader(queue, new ImageLoader.ImageCache() {
            private final LruCache<String, Bitmap> cache = new LruCache<>(20);
            @Override
            public Bitmap getBitmap(String url) { return cache.get(url); }
            @Override
            public void putBitmap(String url, Bitmap bitmap) { cache.put(url, bitmap); }
        });
    }

    public ImageLoader getImageLoader() {
        return imageLoader;
    }

    // 📌 جلب السور
    public void getSurahs(ApiCallback callback) {
        String url = BASE_URL + "surah";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray surahs = response.getJSONArray("data");
                        List<String> list = new ArrayList<>();

                        for (int i = 0; i < surahs.length(); i++) {
                            JSONObject s = surahs.getJSONObject(i);
                            String name = s.getString("name");
                            int number = s.getInt("number");
                            list.add(number + " - " + name);
                        }

                        callback.onSuccess(list);

                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                },
                error -> callback.onError("خطأ في الاتصال")
        );

        queue.add(request);
    }

    // 📌 جلب آيات سورة
    public void getVerses(int surahId, ApiCallback callback) {
        String url = BASE_URL + "surah/" + surahId + "/ar.alafasy";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray ayahs = response.getJSONObject("data").getJSONArray("ayahs");
                        List<String> list = new ArrayList<>();

                        for (int i = 0; i < ayahs.length(); i++) {
                            JSONObject a = ayahs.getJSONObject(i);
                            list.add(a.getString("text"));
                        }

                        callback.onSuccess(list);

                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                },
                error -> callback.onError("فشل تحميل الآيات")
        );

        queue.add(request);
    }

    // 📌 جلب نص آية واحدة
    public void getAyahText(int surahId, int ayahNumber, AyahCallback callback) {
        String url = BASE_URL + "ayah/" + surahId + ":" + ayahNumber;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        String text = response.getJSONObject("data").getString("text");
                        callback.onAyahReceived(text);
                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                },
                error -> callback.onError("فشل تحميل نص الآية")
        );

        queue.add(request);
    }

    public interface AyahCallback {
        void onAyahReceived(String text);
        void onError(String error);
    }

    // 📌 جلب رقم الصفحة لآية معينة
    public void getPageNumber(int surahId, int ayahNumber, PageCallback callback) {
        String url = BASE_URL + "ayah/" + surahId + ":" + ayahNumber;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        int page = response.getJSONObject("data").getInt("page");
                        callback.onPageReceived(page);
                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                },
                error -> callback.onError("فشل جلب بيانات الصفحة")
        );

        queue.add(request);
    }

    public interface PageCallback {
        void onPageReceived(int page);
        void onError(String error);
    }

    // 📌 رابط صورة الصفحة (مصدر AlQuran Cloud الرسمي)
    // 📌 رابط صورة الصفحة (الرابط الأساسي)
    public String getPageImageUrl(int page) {
        if (page < 1) page = 1;
        if (page > 604) page = 604;
        return String.format(java.util.Locale.US,
                "https://quran.islam-db.com/data/pages/quranpages_1024/images/page%03d.png", page);
    }

    // 📌 رابط احتياطي إذا فشل الأساسي
    public String getBackupPageImageUrl(int page) {
        if (page < 1) page = 1;
        if (page > 604) page = 604;
        return "https://cdn.islamic.network/quran/images/" + page + ".png";
    }
}
