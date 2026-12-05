package com.example.polarityorbit;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

public class MenuBackgroundView extends View {

    private static final float TWO_PI = (float) (Math.PI * 2.0);
    private static final float CYCLE = 4f;            // ek demo round ka waqt (seconds)
    private static final float SHIELD_SPEED = 0.55f;  // shield ki raftar (radians per second)
    private static final float SWEEP_DEG = 70f;
    private static final int TICKS = 24;
    private static final int SPARKS = 8;

    private final Paint bgPaint = new Paint();
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shieldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shieldGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint burstPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF shieldRect = new RectF();
    private final float[] tickPts = new float[TICKS * 4];
    private final float[] sparkDx = new float[SPARKS];
    private final float[] sparkDy = new float[SPARKS];

    private final int cyan, magenta, bgColor;
    private final float dp;

    private float w, h, cx, cy;
    private float orbitR, shieldR, outerR, coreR, dotR;
    private float time;
    private long lastNanos;
    private boolean running = true;

    public MenuBackgroundView(Context context) {
        this(context, null);
    }

    public MenuBackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);
        cyan = ContextCompat.getColor(context, R.color.pulse_cyan);
        magenta = ContextCompat.getColor(context, R.color.pulse_magenta);
        bgColor = ContextCompat.getColor(context, R.color.bg_dark);
        dp = context.getResources().getDisplayMetrics().density;

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setColor(0x14FFFFFF);
        linePaint.setStrokeWidth(Math.max(1f, dp));

        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(Math.max(1f, dp));

        tickPaint.setStyle(Paint.Style.STROKE);
        tickPaint.setColor(0x40FFFFFF);
        tickPaint.setStrokeWidth(Math.max(1f, dp));

        shieldPaint.setStyle(Paint.Style.STROKE);
        shieldPaint.setStrokeCap(Paint.Cap.ROUND);
        shieldGlowPaint.setStyle(Paint.Style.STROKE);
        shieldGlowPaint.setStrokeCap(Paint.Cap.ROUND);

        burstPaint.setStyle(Paint.Style.STROKE);
        burstPaint.setStrokeWidth(2f * dp);

        fillPaint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < SPARKS; i++) {
            float a = i * TWO_PI / SPARKS;
            sparkDx[i] = (float) Math.cos(a);
            sparkDy[i] = (float) Math.sin(a);
        }

        lastNanos = System.nanoTime();
    }

    private static int withAlpha(int color, int alpha) {
        if (alpha < 0) alpha = 0;
        if (alpha > 255) alpha = 255;
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    // =====================================================
    //  Size milte hi sab kuch ek baar tayyar karo
    // =====================================================
    @Override
    protected void onSizeChanged(int nw, int nh, int ow, int oh) {
        super.onSizeChanged(nw, nh, ow, oh);
        w = nw;
        h = nh;
        cx = w * 0.5f;
        float freeH = Math.max(h - 520f * dp, 160f * dp);
        cy = freeH * 0.5f;
        orbitR = Math.min(w * 0.34f, freeH * 0.34f);
        shieldR = orbitR * 0.42f;
        outerR = orbitR * 1.15f;
        coreR = orbitR * 0.07f;
        dotR = orbitR * 0.05f;

        shieldRect.set(cx - shieldR, cy - shieldR, cx + shieldR, cy + shieldR);
        shieldPaint.setStrokeWidth(orbitR * 0.06f);
        shieldGlowPaint.setStrokeWidth(orbitR * 0.14f);

        // Bahari ring par tick marks, ek baar nikaal lo
        float t = 3f * dp;
        for (int i = 0; i < TICKS; i++) {
            float a = i * TWO_PI / TICKS;
            float cs = (float) Math.cos(a);
            float sn = (float) Math.sin(a);
            int k = i * 4;
            tickPts[k] = cx + cs * (outerR - t);
            tickPts[k + 1] = cy + sn * (outerR - t);
            tickPts[k + 2] = cx + cs * (outerR + t);
            tickPts[k + 3] = cy + sn * (outerR + t);
        }

        bgPaint.setShader(new RadialGradient(cx, cy, Math.max(w, h) * 0.9f,
                new int[]{0xFF141B30, bgColor},
                null, Shader.TileMode.CLAMP));
    }

    // =====================================================
    //  Draw
    // =====================================================
    @Override
    protected void onDraw(Canvas canvas) {
        if (w <= 0f || h <= 0f) return;

        long now = System.nanoTime();
        float dt = (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        if (dt > 0.05f) dt = 0.05f;
        time += dt;

        canvas.drawRect(0, 0, w, h, bgPaint);

        // Crosshair (blueprint jaisa)
        canvas.drawLine(0, cy, w, cy, linePaint);
        canvas.drawLine(cx, 0, cx, cy + orbitR * 1.9f, linePaint);

        // Patli concentric rings
        ringPaint.setColor(0x33FFFFFF);
        canvas.drawCircle(cx, cy, shieldR, ringPaint);
        ringPaint.setColor(0x14FFFFFF);
        canvas.drawCircle(cx, cy, orbitR * 0.8f, ringPaint);
        ringPaint.setColor(0x26FFFFFF);
        canvas.drawCircle(cx, cy, outerR, ringPaint);
        ringPaint.setColor(0x0FFFFFFF);
        canvas.drawCircle(cx, cy, orbitR * 1.9f, ringPaint);
        ringPaint.setColor(0x0AFFFFFF);
        canvas.drawCircle(cx, cy, orbitR * 2.7f, ringPaint);
        canvas.drawLines(tickPts, tickPaint);

        drawDemo(canvas);

        if (running) {
            postInvalidateOnAnimation();
        }
    }

    // Game ka chhota demo: pulse aata hai, shield usi rang ka ho to absorb karta hai
    private void drawDemo(Canvas canvas) {
        float cyc = time / CYCLE;
        int k = (int) cyc;
        float p = cyc - k;                              // 0..1, round ka hissa
        int color = (k % 2 == 0) ? cyan : magenta;      // har round mein rang badalta hai

        float shieldAng = SHIELD_SPEED * time + 0.5f;
        // Pulse wahin aata hai jahan shield 70% par pahunchega
        float arrivalAng = SHIELD_SPEED * (k * CYCLE + 0.7f * CYCLE) + 0.5f;
        float cs = (float) Math.cos(arrivalAng);
        float sn = (float) Math.sin(arrivalAng);

        // Pulse: bahari ring se shield ki taraf
        if (p >= 0.12f && p < 0.7f) {
            float u = (p - 0.12f) / 0.58f;
            u = u * u * 0.4f + u * 0.6f;                // aakhir mein thoda tez
            float d = outerR + (shieldR + dotR - outerR) * u;
            float fade = Math.min(1f, (p - 0.12f) / 0.08f);

            for (int t = 4; t >= 1; t--) {
                float dd = d + t * dotR * 2.2f;
                fillPaint.setColor(withAlpha(color, (int) (fade * (80 - t * 16))));
                canvas.drawCircle(cx + cs * dd, cy + sn * dd, dotR * (1f - 0.15f * t), fillPaint);
            }
            float px = cx + cs * d;
            float py = cy + sn * d;
            fillPaint.setColor(withAlpha(color, (int) (fade * 50)));
            canvas.drawCircle(px, py, dotR * 2.2f, fillPaint);
            fillPaint.setColor(withAlpha(color, (int) (fade * 255)));
            canvas.drawCircle(px, py, dotR, fillPaint);
            fillPaint.setColor(withAlpha(0xFFFFFFFF, (int) (fade * 255)));
            canvas.drawCircle(px, py, dotR * 0.4f, fillPaint);
        }

        // Shield (sirf yahin halka glow)
        float startDeg = (float) Math.toDegrees(shieldAng) - SWEEP_DEG / 2f;
        shieldGlowPaint.setColor(withAlpha(color, 45));
        canvas.drawArc(shieldRect, startDeg, SWEEP_DEG, false, shieldGlowPaint);
        shieldPaint.setColor(color);
        canvas.drawArc(shieldRect, startDeg, SWEEP_DEG, false, shieldPaint);

        // Absorb hone par phailti hui ring aur chhote sparks
        if (p >= 0.7f && p < 0.92f) {
            float q = (p - 0.7f) / 0.22f;
            float ix = cx + cs * shieldR;
            float iy = cy + sn * shieldR;

            burstPaint.setColor(withAlpha(color, (int) ((1f - q) * 200)));
            canvas.drawCircle(ix, iy, dotR * 1.5f + q * orbitR * 0.3f, burstPaint);

            fillPaint.setColor(withAlpha(color, (int) ((1f - q) * 255)));
            for (int i = 0; i < SPARKS; i++) {
                float sd = q * orbitR * 0.28f;
                canvas.drawCircle(ix + sparkDx[i] * sd, iy + sparkDy[i] * sd,
                        dotR * 0.5f * (1f - q), fillPaint);
            }
        }

        // Core
        ringPaint.setColor(withAlpha(color, 90));
        canvas.drawCircle(cx, cy, coreR * 2.2f, ringPaint);
        fillPaint.setColor(0xFFFFFFFF);
        canvas.drawCircle(cx, cy, coreR, fillPaint);
    }

    // =====================================================
    //  Animation tab chale jab menu nazar aaye
    // =====================================================
    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        lastNanos = System.nanoTime();
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        running = (visibility == VISIBLE);
        if (running) {
            lastNanos = System.nanoTime();
            postInvalidateOnAnimation();
        }
    }
}