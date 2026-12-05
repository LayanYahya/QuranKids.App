package com.example.qurankids;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;
import androidx.appcompat.widget.SwitchCompat;
import com.example.qurankids.database.DatabaseHelper;
import com.example.qurankids.database.NotificationSettings;

public class SettingsActivity extends AppCompatActivity {

    private SwitchCompat reminderSwitch;
    private Button selectTimeBtn, backBtn;
    private TextView timeText;
    private DatabaseHelper db;
    private NotificationSettings settings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        ThemeHelper.forceRtl(this);

        reminderSwitch = findViewById(R.id.reminderSwitch);
        selectTimeBtn = findViewById(R.id.selectTimeBtn);
        timeText = findViewById(R.id.timeText);
        backBtn = findViewById(R.id.backBtn);

        db = new DatabaseHelper(this);
        settings = db.getNotificationSettings();

        reminderSwitch.setChecked(settings.isEnabled());
        timeText.setText(String.format(Locale.getDefault(), "الوقت الحالي: %02d:%02d", settings.getHour(), settings.getMinute()));

        reminderSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.setEnabled(isChecked);
            db.updateNotificationSettings(settings);
            if (isChecked) {
                ReminderManager.scheduleReminder(this, settings.getHour(), settings.getMinute());
                Toast.makeText(this, "تم تفعيل التذكير", Toast.LENGTH_SHORT).show();
            } else {
                ReminderManager.cancelReminder(this);
                Toast.makeText(this, "تم إيقاف التذكير", Toast.LENGTH_SHORT).show();
            }
        });

        selectTimeBtn.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                settings.setHour(hourOfDay);
                settings.setMinute(minute);
                db.updateNotificationSettings(settings);
                timeText.setText(String.format(Locale.getDefault(), "الوقت الحالي: %02d:%02d", hourOfDay, minute));
                if (settings.isEnabled()) {
                    ReminderManager.scheduleReminder(this, hourOfDay, minute);
                }
            }, settings.getHour(), settings.getMinute(), true);
            timePickerDialog.show();
        });

        backBtn.setOnClickListener(v -> finish());
    }
}