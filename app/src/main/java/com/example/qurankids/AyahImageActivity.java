package com.example.qurankids;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageLoader;
import com.example.qurankids.api.QuranApi;

public class AyahImageActivity extends AppCompatActivity {

    ImageView ayahImageView;
    ProgressBar progressBar;
    Button prevAyahBtn, nextAyahBtn;

    private int currentAyah = 1;
    private int fromAyah = 1;
    private int toAyah = 1;
    private int pageNumber = 1;
    private int surahId = 1;

    private QuranApi quranApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ayah_image);
        ThemeHelper.forceRtl(this);

        ayahImageView = findViewById(R.id.ayahImageView);
        progressBar = findViewById(R.id.imageProgressBar);
        prevAyahBtn = findViewById(R.id.prevAyahBtn);
        nextAyahBtn = findViewById(R.id.nextAyahBtn);

        quranApi = new QuranApi(this);

        currentAyah = getIntent().getIntExtra("currentAyah", 1);
        fromAyah = getIntent().getIntExtra("fromAyah", 1);
        toAyah = getIntent().getIntExtra("toAyah", 1);
        surahId = getIntent().getIntExtra("surahId", 1);

        fetchPageAndLoadImage();

        prevAyahBtn.setOnClickListener(v -> {
            if (currentAyah > fromAyah) {
                currentAyah--;
                fetchPageAndLoadImage();
            } else {
                Toast.makeText(this, "هذه أول آية في النطاق", Toast.LENGTH_SHORT).show();
            }
        });

        nextAyahBtn.setOnClickListener(v -> {
            if (currentAyah < toAyah) {
                currentAyah++;
                fetchPageAndLoadImage();
            } else {
                Toast.makeText(this, "هذه آخر آية في النطاق", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchPageAndLoadImage() {
        progressBar.setVisibility(View.VISIBLE);
        int ayah = Math.max(currentAyah, 1);
        
        quranApi.getPageNumber(surahId, ayah, new QuranApi.PageCallback() {
            @Override
            public void onPageReceived(int page) {
                pageNumber = page;
                loadAyahImage();
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AyahImageActivity.this, "فشل جلب بيانات الصفحة", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAyahImage() {
        loadImageFrom(quranApi.getPageImageUrl(pageNumber), true);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("الآية " + currentAyah + " — صفحة " + pageNumber);
        }
    }

    // يحاول الرابط الأساسي، وإذا فشل يجرّب الاحتياطي
    private void loadImageFrom(String imageUrl, final boolean tryBackup) {
        quranApi.getImageLoader().get(imageUrl, new ImageLoader.ImageListener() {
            @Override
            public void onResponse(ImageLoader.ImageContainer response, boolean isImmediate) {
                if (response.getBitmap() != null) {
                    progressBar.setVisibility(View.GONE);
                    ayahImageView.setImageBitmap(response.getBitmap());
                    ayahImageView.setBackgroundColor(0xFFFFFFFF);
                }
            }

            @Override
            public void onErrorResponse(VolleyError error) {
                if (tryBackup) {
                    loadImageFrom(quranApi.getBackupPageImageUrl(pageNumber), false);
                } else {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AyahImageActivity.this, "فشل تحميل الصورة", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }}