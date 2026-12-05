package com.example.qurankids;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.widget.TextViewCompat;

public class SurahSelectionActivity extends AppCompatActivity {

    // ألوان المربعات والحد الأغمق لكل لون
    private final String[] bgColors     = { "#DCCBFF", "#FFF2B3", "#CFE8FF", "#FFD6E7" };
    private final String[] strokeColors = { "#A98FE0", "#E3C94F", "#86BDEB", "#EE9BBF" };
    private final String[] textColors   = { "#4A3F55", "#7A5A4A", "#3A4A5A", "#4A3F55" };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_surah_selection);
        ThemeHelper.forceRtl(this);

        Button back = findViewById(R.id.backButton);
        back.setOnClickListener(v -> finish());

        LinearLayout container = findViewById(R.id.surahListContainer);
        for (int id = 1; id <= 114; id += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = dp(12);
            row.setLayoutParams(rowLp);

            row.addView(createSurahCard(id, true));
            if (id + 1 <= 114) {
                row.addView(createSurahCard(id + 1, false));
            } else {
                View empty = new View(this);
                empty.setLayoutParams(new LinearLayout.LayoutParams(0, dp(120), 1f));
                row.addView(empty);
            }
            container.addView(row);
        }
    }

    private LinearLayout createSurahCard(final int surahId, boolean first) {
        final String name = SurahData.NAMES[surahId - 1];
        final int count = SurahData.getAyahCount(surahId);
        int row = (surahId - 1) / 2;
        int idx = ((surahId - 1) + row) % 4;
        int textColor = Color.parseColor(textColors[idx]);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(8), dp(8), dp(8), dp(8));
        card.setClickable(true);
        card.setFocusable(true);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(bgColors[idx]));
        bg.setStroke(dp(2), Color.parseColor(strokeColors[idx]));   // الحد الغامق
        bg.setCornerRadius(dp(20));
        card.setBackground(bg);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(120), 1f);
        if (first) lp.setMarginEnd(dp(6)); else lp.setMarginStart(dp(6));
        card.setLayoutParams(lp);

        TextView number = new TextView(this);
        number.setText(String.valueOf(surahId));
        number.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        number.setTextColor(textColor);
        number.setGravity(Gravity.CENTER);

        TextView nameView = new TextView(this);
        nameView.setText(name);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        nameView.setTextColor(textColor);
        nameView.setGravity(Gravity.CENTER);
        nameView.setMaxLines(1);
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                nameView, 12, 24, 1, TypedValue.COMPLEX_UNIT_SP);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(40));
        nameLp.topMargin = dp(4);
        nameLp.bottomMargin = dp(4);
        nameView.setLayoutParams(nameLp);

        TextView countView = new TextView(this);
        countView.setText(count + " آية");
        countView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        countView.setTextColor(textColor);
        countView.setGravity(Gravity.CENTER);

        card.addView(number);
        card.addView(nameView);
        card.addView(countView);

        card.setOnClickListener(v -> startRepeatActivity(surahId, name));
        return card;
    }

    private void startRepeatActivity(int surahId, String surahName) {
        Intent intent = new Intent(SurahSelectionActivity.this, RepeatActivity.class);
        intent.putExtra("surahId", surahId);
        intent.putExtra("surahName", surahName);
        startActivity(intent);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}