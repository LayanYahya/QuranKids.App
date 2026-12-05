package com.example.qurankids;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.qurankids.api.QuranApi;
import com.example.qurankids.api.ApiCallback;
import com.example.qurankids.database.DatabaseHelper;
import com.example.qurankids.database.NotificationSettings;
import android.content.Intent;
import android.widget.ImageView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.apply(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ThemeHelper.forceRtl(this);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // 🔔 تشغيل الإشعارات
        DatabaseHelper db = new DatabaseHelper(this);
        NotificationSettings s = db.getNotificationSettings();

        if (s.isEnabled()) {
            ReminderManager.scheduleReminder(this, s.getHour(), s.getMinute());
        }

        // 🌐 استدعاء API لجلب السور
        QuranApi api = new QuranApi(this);

        api.getSurahs(new ApiCallback() {
            @Override
            public void onSuccess(List<String> data) {
                Toast.makeText(MainActivity.this, "تم تحميل السور", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                // Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.startBtn).setOnClickListener(v -> {
            Intent intent = new Intent(this, SurahSelectionActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.settingsBtn).setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.aboutBtn).setOnClickListener(v -> {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateChick();
    }

    private void updateChick() {
        ImageView chick = findViewById(R.id.chickImage);
        if (chick != null) {
            chick.setImageResource(StreakManager.getChickDrawable(this));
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
            ThemeHelper.toggle(this);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("حول التطبيق")
                .setMessage("تطبيق قرآن كيدز يهدف لمساعدة الأطفال على حفظ القرآن الكريم بطريقة سهلة وممتعة.")
                .setPositiveButton("حسناً", null)
                .show();
    }
}