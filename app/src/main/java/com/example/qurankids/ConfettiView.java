package com.example.qurankids;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ConfettiView extends View {

    private static class Piece {
        float x, y, vx, vy, size, rot, vr;
        int color;
    }

    private final List<Piece> pieces = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private ValueAnimator animator;
    private long lastTime;

    private final int[] colors = {
            Color.parseColor("#FF6FA5"), Color.parseColor("#FFD84D"),
            Color.parseColor("#6CC5FF"), Color.parseColor("#7FD99A"),
            Color.parseColor("#B79CFF"), Color.parseColor("#FF9A3C")
    };

    public ConfettiView(Context context) {
        super(context);
    }

    // نناديها من أي صفحة لعرض الاحتفال فوق الشاشة
    public static void show(Activity activity) {
        final ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) return;
        final ConfettiView view = new ConfettiView(activity);
        root.addView(view, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        view.postDelayed(() -> root.removeView(view), 3500);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float d = getResources().getDisplayMetrics().density;
        pieces.clear();
        for (int i = 0; i < 120; i++) {
            Piece p = new Piece();
            p.x = rnd.nextFloat() * w;
            p.y = -rnd.nextFloat() * h * 0.5f;          // تبدأ فوق الشاشة
            p.vx = (rnd.nextFloat() - 0.5f) * 240f * d / 2;
            p.vy = (300f + rnd.nextFloat() * 500f) * d / 2;
            p.size = (6f + rnd.nextFloat() * 8f) * d;
            p.rot = rnd.nextFloat() * 360f;
            p.vr = (rnd.nextFloat() - 0.5f) * 400f;
            p.color = colors[rnd.nextInt(colors.length)];
            pieces.add(p);
        }
        startAnimation();
    }

    private void startAnimation() {
        if (animator != null) animator.cancel();
        lastTime = System.currentTimeMillis();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(3500);
        animator.addUpdateListener(a -> {
            long now = System.currentTimeMillis();
            float dt = (now - lastTime) / 1000f;
            lastTime = now;
            for (Piece p : pieces) {
                p.x += p.vx * dt;
                p.y += p.vy * dt;
                p.rot += p.vr * dt;
            }
            invalidate();
        });
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Piece p : pieces) {
            paint.setColor(p.color);
            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rot);
            canvas.drawRect(-p.size / 2, -p.size / 4, p.size / 2, p.size / 4, paint);
            canvas.restore();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) animator.cancel();
    }
}