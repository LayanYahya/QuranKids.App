package com.example.qurankids;

import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.qurankids.api.QuranApi;
import com.example.qurankids.database.DatabaseHelper;

public class RepeatActivity extends AppCompatActivity {

    TextView  surahNameText, ayahText;
    EditText  fromAyahInput, toAyahInput, repeatCountInput;
    Button    playBtn, stopBtn, nextBtn, prevBtn, viewImageBtn;
    ProgressBar progressBar;

    boolean darkMode = false;
    boolean childMode = false;

    private int surahId      = 1;
    private int fromAyah     = 0;
    private int toAyah       = 0;
    private int repeatCount  = 0;
    private int currentAyah  = 0;
    private int currentRepeat = 0;
    private boolean isRunning = false;

    private DatabaseHelper dbHelper;
    private MediaPlayer mediaPlayer;
    private QuranApi quranApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repeat);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        surahNameText    = findViewById(R.id.surahNameText);
        ayahText         = findViewById(R.id.ayahText);
        fromAyahInput    = findViewById(R.id.fromAyahInput);
        toAyahInput      = findViewById(R.id.toAyahInput);
        repeatCountInput = findViewById(R.id.repeatCountInput);
        playBtn          = findViewById(R.id.playBtn);
        stopBtn          = findViewById(R.id.stopBtn);
        nextBtn          = findViewById(R.id.nextBtn);
        prevBtn          = findViewById(R.id.prevBtn);
        viewImageBtn     = findViewById(R.id.viewImageBtn);
        progressBar      = findViewById(R.id.progressBar);

        dbHelper = new DatabaseHelper(this);
        quranApi = new QuranApi(this);

        surahId          = getIntent().getIntExtra("surahId",   1);
        String surahName = getIntent().getStringExtra("surahName");

        // 🔄 استعادة آخر نطاق من SQLite (مثلاً 5 إلى 10)
        int[] lastRange = dbHelper.getLastRange(surahId);
        if (lastRange != null) {
            fromAyahInput.setText(String.valueOf(lastRange[0]));
            toAyahInput.setText(String.valueOf(lastRange[1]));
            repeatCountInput.setText(String.valueOf(lastRange[2]));
            Toast.makeText(this, "تم استعادة آخر نطاق محدد لهذه السورة", Toast.LENGTH_SHORT).show();
        }

        if (surahName != null)
            surahNameText.setText(surahName);

        // تعبئة النطاق تلقائياً بعدد آيات السورة الصحيح
        int surahAyahCount = SurahData.getAyahCount(surahId);
        if (lastRange == null && surahAyahCount > 0) {
            fromAyahInput.setText("1");
            toAyahInput.setText(String.valueOf(surahAyahCount));
        }
        toAyahInput.setHint("إلى الآية (الحد الأقصى " + surahAyahCount + ")");

        playBtn.setOnClickListener(v -> {
            if (isRunning && mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                playBtn.setText("▶️ استئناف");
                return;
            }

            if (isRunning && mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                playBtn.setText("⏸ مؤقت");
                return;
            }

            String fromStr   = fromAyahInput.getText().toString().trim();
            String toStr     = toAyahInput.getText().toString().trim();
            String repeatStr = repeatCountInput.getText().toString().trim();

            if (fromStr.isEmpty() || toStr.isEmpty() || repeatStr.isEmpty()) {
                Toast.makeText(this, "املأ كل الحقول أولاً", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                fromAyah    = Integer.parseInt(fromStr);
                toAyah      = Integer.parseInt(toStr);
                repeatCount = Integer.parseInt(repeatStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "أدخل أرقاماً صحيحة", Toast.LENGTH_SHORT).show();
                return;
            }

            if (fromAyah <= 0 || toAyah <= 0 || repeatCount <= 0) {
                Toast.makeText(this, "القيم يجب أن تكون أكبر من صفر", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ التحقق من عدد آيات السورة
            int maxAyah = SurahData.getAyahCount(surahId);
            if (fromAyah > maxAyah || toAyah > maxAyah) {
                Toast.makeText(this, "عدد آيات هذه السورة " + maxAyah + " آية فقط", Toast.LENGTH_LONG).show();
                return;
            }

            // 💾 حفظ النطاق الحالي فوراً في SQLite
            dbHelper.saveLastRange(surahId, fromAyah, toAyah, repeatCount);
            if (fromAyah > toAyah) {
                Toast.makeText(this, "من الآية يجب أن يكون أصغر أو يساوي إلى الآية", Toast.LENGTH_SHORT).show();
                return;
            }

            currentAyah   = fromAyah;
            currentRepeat = 1;
            isRunning     = true;

            int totalSteps = (toAyah - fromAyah + 1) * repeatCount;
            progressBar.setMax(totalSteps);
            progressBar.setProgress(0);
            progressBar.setVisibility(View.VISIBLE);
            playBtn.setText("⏸ مؤقت");

            updateDisplay();
            fetchAyahTextAndPlay();
        });

        stopBtn.setOnClickListener(v -> {
            stopRepeat();
            Toast.makeText(this, "تم إيقاف التكرار", Toast.LENGTH_SHORT).show();
        });

        nextBtn.setOnClickListener(v -> {
            if (isRangeNotInitialized()) {
                Toast.makeText(this, "اضغط تشغيل أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentAyah < toAyah) {
                currentAyah++;
                currentRepeat = 1;
                updateDisplay();
                fetchAyahTextAndPlay();
            } else {
                Toast.makeText(this, "وصلت لنهاية النطاق", Toast.LENGTH_SHORT).show();
            }
        });

        prevBtn.setOnClickListener(v -> {
            if (isRangeNotInitialized()) {
                Toast.makeText(this, "اضغط تشغيل أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            if (currentAyah > fromAyah) {
                currentAyah--;
                currentRepeat = 1;
                updateDisplay();
                fetchAyahTextAndPlay();
            } else {
                Toast.makeText(this, "أنت في أول آية في النطاق", Toast.LENGTH_SHORT).show();
            }
        });

        viewImageBtn.setOnClickListener(v -> {
            try {
                Intent i = new Intent(this, AyahImageActivity.class);
                int ayahToView = currentAyah > 0 ? currentAyah : 1;
                String fromStr = fromAyahInput.getText().toString().trim();
                
                if (currentAyah <= 0 && !fromStr.isEmpty()) {
                    try {
                        ayahToView = Integer.parseInt(fromStr);
                    } catch (Exception ignored) {}
                }
                
                i.putExtra("currentAyah", ayahToView);
                i.putExtra("fromAyah", fromAyah > 0 ? fromAyah : 1);
                i.putExtra("toAyah", toAyah > 0 ? toAyah : Math.max(1, SurahData.getAyahCount(surahId)));
                i.putExtra("surahId", surahId);
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(this, "يرجى إدخال أرقام الآيات أولاً", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchAyahTextAndPlay() {
        if (!isRunning) return;

        ayahText.setVisibility(View.VISIBLE);
        ayahText.setText("جاري التحميل...");

        quranApi.getAyahText(surahId, currentAyah, new QuranApi.AyahCallback() {
            @Override
            public void onAyahReceived(String text) {
                ayahText.setText(text);
                playAudioForCurrentAyah();
            }

            @Override
            public void onError(String error) {
                ayahText.setText("تعذر تحميل النص");
                playAudioForCurrentAyah();
            }
        });
    }

    private void playAudioForCurrentAyah() {
        if (!isRunning) return;

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        // رابط الصوت (رقم السورة 3 خانات + رقم الآية 3 خانات)
        String audioUrl = String.format(java.util.Locale.US, "https://everyayah.com/data/Alafasy_128kbps/%03d%03d.mp3", surahId, currentAyah);

        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(audioUrl);
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(mp -> mediaPlayer.start());

            mediaPlayer.setOnCompletionListener(mp -> {
                // حفظ التقدم
                dbHelper.updateProgress(surahId, currentAyah, currentRepeat,
                        new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",
                                java.util.Locale.getDefault()).format(new java.util.Date()));

                if (currentRepeat < repeatCount) {
                    currentRepeat++;
                    updateDisplay();
                    playAudioForCurrentAyah();
                } else {
                    if (currentAyah < toAyah) {
                        currentAyah++;
                        currentRepeat = 1;
                        updateDisplay();
                        fetchAyahTextAndPlay();
                    } else {
                        isRunning = false;
                        progressBar.setProgress(progressBar.getMax());
                        playBtn.setText("▶️ تشغيل");
                        StreakManager.recordCompletion(this);
                        ConfettiView.show(this);
                        Toast.makeText(this, "🎉 انتهى التكرار بنجاح!", Toast.LENGTH_LONG).show();
                    }
                }
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(RepeatActivity.this, "جاري تشغيل التكرار...", Toast.LENGTH_SHORT).show();
                handleAudioErrorFallback();
                return true;
            });

        } catch (Exception e) {
            handleAudioErrorFallback();
        }
    }

    private void handleAudioErrorFallback() {
        if (currentRepeat < repeatCount) {
            currentRepeat++;
            updateDisplay();
            playAudioForCurrentAyah();
        } else if (currentAyah < toAyah) {
            currentAyah++;
            currentRepeat = 1;
            updateDisplay();
            fetchAyahTextAndPlay();
        } else {
            isRunning = false;
            playBtn.setText("▶️ تشغيل");
        }
    }



    private void updateDisplay() {
        String intentName = getIntent().getStringExtra("surahName");
        String name = (intentName != null) ? intentName : getString(R.string.default_surah_name);
        surahNameText.setText(getString(R.string.surah_progress_format, name, currentAyah, currentRepeat, repeatCount));
        int done = (currentAyah - fromAyah) * repeatCount + (currentRepeat - 1);
        progressBar.setProgress(done);
    }

    private void stopRepeat() {
        isRunning = false;
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
        progressBar.setVisibility(View.GONE);
        playBtn.setText("▶️ تشغيل");
    }

    private boolean isRangeNotInitialized() {
        return fromAyah <= 0 || toAyah <= 0 || repeatCount <= 0 || currentAyah < fromAyah;
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            playBtn.setText("▶️ استئناف");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        if (id == R.id.action_night_mode) {
            toggleNightMode();
            return true;
        }
        if (id == R.id.action_child_mode) {
            toggleChildMode();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("حول التطبيق")
                .setMessage("تطبيق قرآن كيدز هو تطبيق تعليمي يهدف لمساعدة الأطفال على حفظ القرآن الكريم من خلال التكرار التفاعلي.")
                .setPositiveButton("حسناً", null)
                .show();
    }

    private void toggleChildMode() {
        childMode = !childMode;
        if (childMode) {
            ayahText.setTextSize(28);
            surahNameText.setTextSize(32);
            Toast.makeText(this, "تم تفعيل وضع الطفل 👶", Toast.LENGTH_SHORT).show();
        } else {
            ayahText.setTextSize(20);
            surahNameText.setTextSize(26);
            Toast.makeText(this, "تم إيقاف وضع الطفل", Toast.LENGTH_SHORT).show();
        }
    }

    // الوضع الليلي
    // الوضع الليلي لكل التطبيق
    private void toggleNightMode() {
        ThemeHelper.toggle(this);
    }

}