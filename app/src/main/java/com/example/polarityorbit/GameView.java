package com.example.polarityorbit;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.core.content.ContextCompat;

import java.util.Random;

public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    public interface GameListener {
        void onGameOver(int score, int levelReached);
    }

    private static final float MAX_DT = 0.05f;
    private static final long TARGET_FRAME_MS = 16;
    private static final float TWO_PI = (float) (Math.PI * 2.0);
    private static final boolean SHOW_FPS = false;
    private static final int MAX_LIVES = 3;
    private static final int LEVEL_BONUS = 50;

    // ---- Thread / loop ----
    private final SurfaceHolder holder;
    private Thread gameThread;
    private volatile boolean running = false;

    // ---- Screen ke measurements ----
    private float width, height;
    private float cx, cy;
    private float arenaRadius;
    private float coreRadius;

    // ---- Waqt aur FPS ----
    private float time;
    private float fpsTimer;
    private int fpsFrames;
    private String fpsText = "FPS: --";

    // ---- Paints ----
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int bgColor;

    // ---- Background aur arena ----
    private static final int STAR_COUNT = 40;
    private static final int SPOKE_COUNT = 12;
    private static final int DASH_COUNT = 28;

    private final float[] starX = new float[STAR_COUNT];
    private final float[] starY = new float[STAR_COUNT];
    private final int[] starLayer = new int[STAR_COUNT];
    private final float[] starPhase = new float[STAR_COUNT];
    private final float[] spokes = new float[SPOKE_COUNT * 4];
    private final RectF arenaRect = new RectF();
    private float arenaRot;

    private volatile Bitmap bgBitmap;
    private final Paint bgPaint = new Paint();
    private final Paint vignettePaint = new Paint();
    private final Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arenaGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint spokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // ---- Shield ----
    private static final float SHIELD_SWEEP_DEG = 70f;
    private static final float SHIELD_HALF_RAD =
            (float) Math.toRadians(SHIELD_SWEEP_DEG / 2f);
    private volatile float shieldAngle = (float) (-Math.PI / 2);
    private volatile boolean shieldCyan = true;
    private float shieldRadius;
    private final RectF shieldRect = new RectF();
    private final Paint shieldPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shieldGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);   // NEW (Step 17)
    private final Paint shieldShinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);  // NEW (Step 17)
    private int cyanColor, magentaColor;

    // ---- Joystick aur FLIP button ---- NEW (Step 17)
    private static final float FLIP_ANIM_TIME = 0.15f;
    private float joyCx, joyCy, joyBaseR, joyKnobR, joyHitR;
    private volatile float knobX, knobY;
    private int joyPointerId = -1;
    private volatile boolean joyActive;
    private float flipCx, flipCy, flipR, flipHitR;
    private volatile float flipAnim;
    private final Paint joyBasePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint joyRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint joyKnobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flipFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flipRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flipTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // ---- Pulses ----
    private static final int MAX_PULSES = 24;
    private final Pulse[] pulses = new Pulse[MAX_PULSES];
    private final Random rnd = new Random();
    private int levelNum = 1;
    private LevelConfig level = LevelConfig.get(1);
    private float spawnTimer = 1f;
    private float pulseRadius;
    private final Paint pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // ---- Game state ----
    private int score;
    private int lives = MAX_LIVES;
    private int combo;
    private int absorbed;
    private volatile boolean gameOver;
    private volatile GameListener listener;

    // ---- HUD ----
    private String scoreText = "";
    private String levelText = "";
    private String comboText = "";
    private float margin, hudTop, lifeRadius;
    private final Paint scorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint levelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint comboPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lifeFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint lifeEmptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barBgRect = new RectF();
    private final RectF barFillRect = new RectF();

    // ---- Effects ----
    private static final int MAX_PARTICLES = 80;
    private static final int MAX_POPUPS = 12;
    private static final float FLASH_TIME = 0.25f;
    private static final float BANNER_TIME = 1.6f;

    private final Particle[] particles = new Particle[MAX_PARTICLES];
    private final ScorePopup[] popups = new ScorePopup[MAX_POPUPS];

    private float shieldFlash;
    private float screenFlash;
    private String bannerText = "";
    private float bannerTimer;

    private int hitRedColor;
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint popupPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flashPaint = new Paint();
    private final Paint bannerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GameView(Context context) {
        this(context, null);
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        holder = getHolder();
        holder.addCallback(this);
        initPaints(context);

        for (int i = 0; i < MAX_PULSES; i++) {
            pulses[i] = new Pulse();
        }
        for (int i = 0; i < MAX_PARTICLES; i++) {
            particles[i] = new Particle();
        }
        for (int i = 0; i < MAX_POPUPS; i++) {
            popups[i] = new ScorePopup();
        }
        startLevel(1);
    }

    // NEW (Step 17): rang mein alpha (transparency) lagane ka helper, koi object nahi banta
    private static int withAlpha(int color, int alpha) {
        if (alpha < 0) alpha = 0;
        if (alpha > 255) alpha = 255;
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private void initPaints(Context context) {
        bgColor = ContextCompat.getColor(context, R.color.bg_dark);

        gridPaint.setColor(ContextCompat.getColor(context, R.color.grid_line));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2f);

        ringPaint.setColor(ContextCompat.getColor(context, R.color.text_dim));
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);

        corePaint.setColor(ContextCompat.getColor(context, R.color.core_glow));
        corePaint.setStyle(Paint.Style.FILL);

        glowPaint.setColor(ContextCompat.getColor(context, R.color.core_glow));
        glowPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(ContextCompat.getColor(context, R.color.text_dim));

        cyanColor = ContextCompat.getColor(context, R.color.pulse_cyan);
        magentaColor = ContextCompat.getColor(context, R.color.pulse_magenta);

        shieldPaint.setStyle(Paint.Style.STROKE);
        shieldPaint.setStrokeCap(Paint.Cap.ROUND);

        // NEW (Step 17): shield ka glow aur andar ki safed chamak
        shieldGlowPaint.setStyle(Paint.Style.STROKE);
        shieldGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        shieldShinePaint.setStyle(Paint.Style.STROKE);
        shieldShinePaint.setStrokeCap(Paint.Cap.ROUND);
        shieldShinePaint.setColor(0xB4FFFFFF);

        pulsePaint.setStyle(Paint.Style.FILL);

        hitRedColor = ContextCompat.getColor(context, R.color.hit_red);

        particlePaint.setStyle(Paint.Style.FILL);

        popupPaint.setTextAlign(Paint.Align.CENTER);
        popupPaint.setFakeBoldText(true);

        flashPaint.setStyle(Paint.Style.FILL);
        flashPaint.setColor(hitRedColor);

        bannerPaint.setTextAlign(Paint.Align.CENTER);
        bannerPaint.setFakeBoldText(true);
        bannerPaint.setColor(cyanColor);

        int white = ContextCompat.getColor(context, R.color.text_main);
        int dim = ContextCompat.getColor(context, R.color.text_dim);

        scorePaint.setColor(white);
        scorePaint.setTextAlign(Paint.Align.LEFT);
        scorePaint.setFakeBoldText(true);

        levelPaint.setColor(white);
        levelPaint.setTextAlign(Paint.Align.CENTER);
        levelPaint.setFakeBoldText(true);

        comboPaint.setColor(dim);
        comboPaint.setTextAlign(Paint.Align.LEFT);
        comboPaint.setFakeBoldText(true);

        lifeFillPaint.setColor(hitRedColor);
        lifeFillPaint.setStyle(Paint.Style.FILL);

        lifeEmptyPaint.setColor(dim);
        lifeEmptyPaint.setStyle(Paint.Style.STROKE);
        lifeEmptyPaint.setStrokeWidth(3f);

        barBgPaint.setColor(ContextCompat.getColor(context, R.color.grid_line));
        barBgPaint.setStyle(Paint.Style.FILL);

        barFillPaint.setColor(cyanColor);
        barFillPaint.setStyle(Paint.Style.FILL);

        starPaint.setColor(white);
        starPaint.setStyle(Paint.Style.FILL);

        arenaGlowPaint.setColor(cyanColor);
        arenaGlowPaint.setStyle(Paint.Style.STROKE);
        arenaGlowPaint.setAlpha(22);

        spokePaint.setColor(ContextCompat.getColor(context, R.color.grid_line));
        spokePaint.setStyle(Paint.Style.STROKE);
        spokePaint.setStrokeWidth(2f);
        spokePaint.setAlpha(140);

        // NEW (Step 17): joystick aur FLIP ke paints
        joyBasePaint.setStyle(Paint.Style.FILL);
        joyBasePaint.setColor(0x1AFFFFFF);          // bohot halka safed, transparent

        joyRingPaint.setStyle(Paint.Style.STROKE);
        joyKnobPaint.setStyle(Paint.Style.FILL);

        flipFillPaint.setStyle(Paint.Style.FILL);
        flipRingPaint.setStyle(Paint.Style.STROKE);

        flipTextPaint.setColor(0xD2FFFFFF);
        flipTextPaint.setTextAlign(Paint.Align.CENTER);
        flipTextPaint.setFakeBoldText(true);
    }

    public void setGameListener(GameListener l) {
        this.listener = l;
    }

    // =====================================================
    //  Lifecycle
    // =====================================================
    public void resume() {
        if (running) return;
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void pause() {
        running = false;
        if (gameThread != null) {
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            gameThread = null;
        }
        releaseJoystick();      // NEW (Step 17): pause par joystick chhor do
    }

    // =====================================================
    //  Game loop
    // =====================================================
    @Override
    public void run() {
        long last = System.nanoTime();

        while (running) {
            long frameStart = System.nanoTime();
            float dt = (frameStart - last) / 1_000_000_000f;
            last = frameStart;
            if (dt > MAX_DT) dt = MAX_DT;

            if (holder.getSurface().isValid()) {
                update(dt);
                drawFrame();
            }

            long frameMs = (System.nanoTime() - frameStart) / 1_000_000L;
            long sleepMs = TARGET_FRAME_MS - frameMs;
            if (sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException ignored) {
                }
            }
        }
    }

    // =====================================================
    //  Update
    // =====================================================
    private void update(float dt) {
        time += dt;

        fpsFrames++;
        fpsTimer += dt;
        if (fpsTimer >= 1f) {
            fpsText = "FPS: " + fpsFrames;
            fpsFrames = 0;
            fpsTimer = 0f;
        }

        if (arenaRadius <= 0f) return;

        updateBackground(dt);
        updateEffects(dt);

        if (gameOver) return;

        if (bannerTimer <= 0f) {
            updateSpawning(dt);
        }
        updatePulses(dt);
    }

    private void updateBackground(float dt) {
        arenaRot += 8f * dt;
        if (arenaRot >= 360f) arenaRot -= 360f;

        for (int i = 0; i < STAR_COUNT; i++) {
            float speed = width * 0.012f * (1 + starLayer[i]);
            starY[i] += speed * dt;
            if (starY[i] > height) {
                starY[i] = -2f;
                starX[i] = rnd.nextFloat() * width;
            }
        }
    }

    private void updateEffects(float dt) {
        if (shieldFlash > 0f) shieldFlash -= dt;
        if (screenFlash > 0f) screenFlash -= dt;
        if (bannerTimer > 0f) bannerTimer -= dt;
        if (flipAnim > 0f) flipAnim -= dt;               // NEW (Step 17)

        for (Particle p : particles) {
            if (p.active) p.update(dt);
        }
        for (ScorePopup s : popups) {
            if (s.active) s.update(dt);
        }
    }

    private void spawnSparks(float x, float y, int color, int count) {
        int made = 0;
        for (Particle p : particles) {
            if (p.active) continue;
            float a = rnd.nextFloat() * TWO_PI;
            float sp = arenaRadius * (0.4f + rnd.nextFloat() * 0.8f);
            p.spawn(x, y,
                    (float) Math.cos(a) * sp,
                    (float) Math.sin(a) * sp,
                    0.35f + rnd.nextFloat() * 0.25f,
                    color);
            made++;
            if (made >= count) return;
        }
    }

    private void spawnPopup(float x, float y, String text, int color) {
        for (ScorePopup s : popups) {
            if (!s.active) {
                s.spawn(x, y, text, color);
                return;
            }
        }
    }

    private void showBanner(String text) {
        bannerText = text;
        bannerTimer = BANNER_TIME;
    }

    // ---- spawn ----
    private void updateSpawning(float dt) {
        spawnTimer -= dt;
        if (spawnTimer > 0f) return;
        spawnTimer = level.spawnInterval;

        int count = 1;
        if (level.maxGroup >= 2 && rnd.nextFloat() < level.groupChance) {
            count = 2 + rnd.nextInt(level.maxGroup - 1);
        }

        float baseAngle = rnd.nextFloat() * TWO_PI;
        for (int i = 0; i < count; i++) {
            float angle = baseAngle + i * TWO_PI / count;
            spawnPulse(angle, rnd.nextFloat() < level.cyanChance);
        }
    }

    private void spawnPulse(float angle, boolean cyan) {
        for (Pulse p : pulses) {
            if (!p.active) {
                p.spawn(angle, arenaRadius, cyan);
                return;
            }
        }
    }

    // ---- movement aur collision ----
    private void updatePulses(float dt) {
        float speedPx = level.speed * arenaRadius;
        float hitDist = shieldRadius + pulseRadius;
        float sAngle = shieldAngle;
        boolean sCyan = shieldCyan;

        for (Pulse p : pulses) {
            if (!p.active) continue;

            float prev = p.dist;
            p.update(dt, speedPx);

            if (prev > hitDist && p.dist <= hitDist) {
                if (angleDiff(p.angle, sAngle) <= SHIELD_HALF_RAD) {
                    if (p.cyan == sCyan) {
                        onAbsorb(p);
                    } else {
                        onWrongPolarity(p);
                    }
                    p.active = false;
                    continue;
                }
            }

            if (p.dist <= coreRadius) {
                p.active = false;
                onCoreHit();
            }

            if (gameOver) return;
        }
    }

    private static float angleDiff(float a, float b) {
        float d = a - b;
        while (d > Math.PI) d -= TWO_PI;
        while (d < -Math.PI) d += TWO_PI;
        return Math.abs(d);
    }

    private int multiplier() {
        return Math.min(5, 1 + combo / 3);
    }

    private float impactX(Pulse p) {
        return cx + (float) Math.cos(p.angle) * shieldRadius;
    }

    private float impactY(Pulse p) {
        return cy + (float) Math.sin(p.angle) * shieldRadius;
    }

    private void onAbsorb(Pulse p) {
        int gain = 10 * multiplier();
        score += gain;
        combo++;
        absorbed++;
        refreshHud();

        int c = p.cyan ? cyanColor : magentaColor;
        float ix = impactX(p);
        float iy = impactY(p);
        spawnSparks(ix, iy, c, 10);
        spawnPopup(ix, iy, "+" + gain, c);

        if (absorbed >= level.target) {
            onLevelComplete();
        }
    }

    private void onWrongPolarity(Pulse p) {
        combo = 0;
        refreshHud();

        float ix = impactX(p);
        float iy = impactY(p);
        shieldFlash = FLASH_TIME;
        spawnSparks(ix, iy, hitRedColor, 8);
        spawnPopup(ix, iy, "X", hitRedColor);
    }

    private void onCoreHit() {
        lives--;
        combo = 0;

        screenFlash = FLASH_TIME;
        spawnSparks(cx, cy, hitRedColor, 16);

        refreshHud();
        if (lives <= 0) {
            triggerGameOver();
        }
    }

    private void onLevelComplete() {
        score += LEVEL_BONUS;
        spawnSparks(cx, cy, cyanColor, 20);
        startLevel(levelNum + 1);
    }

    private void startLevel(int n) {
        levelNum = n;
        level = LevelConfig.get(n);
        absorbed = 0;
        spawnTimer = 1f;
        for (Pulse p : pulses) {
            p.active = false;
        }
        showBanner("LEVEL " + n);
        refreshHud();
    }

    private void triggerGameOver() {
        if (gameOver) return;
        gameOver = true;
        GameListener l = listener;
        if (l != null) {
            l.onGameOver(score, levelNum);
        }
    }

    private void refreshHud() {
        scoreText = "SCORE " + score;
        levelText = "LEVEL " + levelNum;
        comboText = "x" + multiplier();
    }

    // =====================================================
    //  Draw
    // =====================================================
    private void drawFrame() {
        Canvas canvas;
        try {
            canvas = holder.lockCanvas();
        } catch (Exception e) {
            return;
        }
        if (canvas == null) return;
        try {
            render(canvas);
        } finally {
            holder.unlockCanvasAndPost(canvas);
        }
    }

    private void render(Canvas canvas) {
        Bitmap bg = bgBitmap;
        if (bg != null) {
            canvas.drawBitmap(bg, 0, 0, null);
        } else {
            canvas.drawColor(bgColor);
        }

        drawStars(canvas);
        drawArena(canvas);

        int polarityColor = shieldCyan ? cyanColor : magentaColor;

        // NEW (Step 17): core ke gird teen tehon ka glow
        float beat = (float) Math.sin(time * 3f);
        float gr = coreRadius * (1f + 0.1f * beat);
        glowPaint.setColor(withAlpha(polarityColor, 28));
        canvas.drawCircle(cx, cy, gr * 3.4f, glowPaint);
        glowPaint.setColor(withAlpha(polarityColor, 50));
        canvas.drawCircle(cx, cy, gr * 2.4f, glowPaint);
        glowPaint.setColor(withAlpha(polarityColor, 90));
        canvas.drawCircle(cx, cy, gr * 1.6f, glowPaint);
        canvas.drawCircle(cx, cy, coreRadius, corePaint);

        // NEW (Step 17): shield = glow + rangeen kamaan + safed chamak
        int sc = shieldFlash > 0f ? hitRedColor : polarityColor;
        float startDeg = (float) Math.toDegrees(shieldAngle) - SHIELD_SWEEP_DEG / 2f;
        shieldGlowPaint.setColor(withAlpha(sc, 55));
        canvas.drawArc(shieldRect, startDeg, SHIELD_SWEEP_DEG, false, shieldGlowPaint);
        shieldPaint.setColor(sc);
        canvas.drawArc(shieldRect, startDeg, SHIELD_SWEEP_DEG, false, shieldPaint);
        canvas.drawArc(shieldRect, startDeg + 6f, SHIELD_SWEEP_DEG - 12f, false, shieldShinePaint);

        // NEW (Step 17): pulses ke peeche dum (trail)
        for (Pulse p : pulses) {
            if (!p.active) continue;
            float cs = (float) Math.cos(p.angle);
            float sn = (float) Math.sin(p.angle);
            int c = p.cyan ? cyanColor : magentaColor;

            for (int t = 4; t >= 1; t--) {
                float d = p.dist + t * pulseRadius * 1.5f;
                pulsePaint.setColor(withAlpha(c, 70 - t * 14));
                canvas.drawCircle(cx + cs * d, cy + sn * d,
                        pulseRadius * (1f - 0.15f * t), pulsePaint);
            }

            float px = cx + cs * p.dist;
            float py = cy + sn * p.dist;

            pulsePaint.setColor(withAlpha(c, 60));
            canvas.drawCircle(px, py, pulseRadius * 2f, pulsePaint);
            pulsePaint.setColor(c);
            canvas.drawCircle(px, py, pulseRadius, pulsePaint);
            canvas.drawCircle(px, py, pulseRadius * 0.4f, corePaint);
        }

        // Sparks
        for (Particle p : particles) {
            if (!p.active) continue;
            particlePaint.setColor(p.color);
            particlePaint.setAlpha((int) (255 * p.alpha()));
            canvas.drawCircle(p.x, p.y, pulseRadius * 0.35f, particlePaint);
        }

        // Score popups
        for (ScorePopup s : popups) {
            if (!s.active) continue;
            popupPaint.setColor(s.color);
            popupPaint.setAlpha((int) (255 * s.alpha()));
            canvas.drawText(s.text, s.x, s.y, popupPaint);
        }

        // Core hit par laal parda
        if (screenFlash > 0f) {
            flashPaint.setColor(hitRedColor);
            flashPaint.setAlpha((int) (110 * (screenFlash / FLASH_TIME)));
            canvas.drawRect(0, 0, width, height, flashPaint);
        }

        drawHud(canvas);
        drawControls(canvas, polarityColor);        // NEW (Step 17)

        // Banner
        float textY = cy - (bannerPaint.ascent() + bannerPaint.descent()) / 2f;
        if (gameOver) {
            bannerPaint.setColor(hitRedColor);
            canvas.drawText("GAME OVER", cx, textY, bannerPaint);
        } else if (bannerTimer > 0f) {
            float elapsed = BANNER_TIME - bannerTimer;
            float a = Math.min(1f, Math.min(elapsed / 0.3f, bannerTimer / 0.4f));
            bannerPaint.setColor(cyanColor);
            bannerPaint.setAlpha((int) (255 * Math.max(0f, a)));
            canvas.drawText(bannerText, cx, textY, bannerPaint);
        }

        if (SHOW_FPS) {
            canvas.drawText(fpsText, margin, height - margin, textPaint);
        }
    }

    // ---- NEW (Step 17): joystick aur FLIP button ----
    private void drawControls(Canvas canvas, int polarityColor) {
        boolean active = joyActive;

        // Joystick ka base (transparent)
        canvas.drawCircle(joyCx, joyCy, joyBaseR, joyBasePaint);
        joyRingPaint.setColor(withAlpha(polarityColor, active ? 130 : 70));
        canvas.drawCircle(joyCx, joyCy, joyBaseR, joyRingPaint);
        joyRingPaint.setColor(withAlpha(polarityColor, 35));
        canvas.drawCircle(joyCx, joyCy, joyBaseR * 0.55f, joyRingPaint);

        // Knob
        joyKnobPaint.setColor(withAlpha(polarityColor, active ? 150 : 90));
        canvas.drawCircle(knobX, knobY, joyKnobR, joyKnobPaint);

        // FLIP button: dabane par thoda chhota aur roshan
        float press = Math.max(0f, flipAnim) / FLIP_ANIM_TIME;
        float r = flipR * (1f - 0.1f * press);
        flipFillPaint.setColor(withAlpha(polarityColor, 35 + (int) (70 * press)));
        canvas.drawCircle(flipCx, flipCy, r, flipFillPaint);
        flipRingPaint.setColor(withAlpha(polarityColor, 140));
        canvas.drawCircle(flipCx, flipCy, r, flipRingPaint);

        float ty = flipCy - (flipTextPaint.ascent() + flipTextPaint.descent()) / 2f;
        canvas.drawText("FLIP", flipCx, ty, flipTextPaint);
    }

    private void drawStars(Canvas canvas) {
        for (int i = 0; i < STAR_COUNT; i++) {
            int layer = starLayer[i];
            float twinkle = (float) Math.sin(time * 2f + starPhase[i]);
            int alpha = (int) (70 + 50 * layer + 40 * twinkle);
            if (alpha < 0) alpha = 0;
            if (alpha > 255) alpha = 255;
            starPaint.setAlpha(alpha);
            canvas.drawCircle(starX[i], starY[i], width * 0.0018f * (1 + layer), starPaint);
        }
    }

    private void drawArena(Canvas canvas) {
        canvas.drawCircle(cx, cy, arenaRadius * 0.62f, gridPaint);
        canvas.drawCircle(cx, cy, shieldRadius, gridPaint);
        for (int i = 0; i < SPOKE_COUNT; i++) {
            int k = i * 4;
            canvas.drawLine(spokes[k], spokes[k + 1], spokes[k + 2], spokes[k + 3], spokePaint);
        }

        canvas.drawCircle(cx, cy, arenaRadius, arenaGlowPaint);

        float step = 360f / DASH_COUNT;
        float sweep = step * 0.55f;
        for (int i = 0; i < DASH_COUNT; i++) {
            canvas.drawArc(arenaRect, arenaRot + i * step, sweep, false, ringPaint);
        }
    }

    // ---- HUD ----
    private void drawHud(Canvas canvas) {
        canvas.drawText(scoreText, margin, hudTop, scorePaint);
        canvas.drawText(levelText, cx, hudTop, levelPaint);

        float rowY = hudTop + lifeRadius * 2.6f;
        float step = lifeRadius * 2.8f;
        for (int i = 0; i < MAX_LIVES; i++) {
            float lx = margin + lifeRadius + i * step;
            if (i < lives) {
                canvas.drawCircle(lx, rowY, lifeRadius, lifeFillPaint);
            } else {
                canvas.drawCircle(lx, rowY, lifeRadius, lifeEmptyPaint);
            }
        }
        float comboX = margin + MAX_LIVES * step + lifeRadius;
        canvas.drawText(comboText, comboX, rowY + lifeRadius * 0.9f, comboPaint);

        float barH = height * 0.008f;
        float barTop = rowY + lifeRadius * 2f;
        barBgRect.set(margin, barTop, width - margin, barTop + barH);
        canvas.drawRoundRect(barBgRect, barH, barH, barBgPaint);

        float fraction = Math.min(1f, absorbed / (float) level.target);
        if (fraction > 0f) {
            barFillRect.set(margin, barTop,
                    margin + (width - 2f * margin) * fraction, barTop + barH);
            canvas.drawRoundRect(barFillRect, barH, barH, barFillPaint);
        }
    }

    // =====================================================
    //  SurfaceHolder.Callback
    // =====================================================
    @Override
    public void surfaceCreated(SurfaceHolder h) {
    }

    @Override
    public void surfaceChanged(SurfaceHolder h, int format, int w, int h2) {
        if (w <= 0 || h2 <= 0) return;
        width = w;
        height = h2;
        cx = w / 2f;
        cy = h2 * 0.42f;                              // NEW (Step 17): arena thoda upar
        arenaRadius = Math.min(w, h2) * 0.46f;
        coreRadius = arenaRadius * 0.08f;
        textPaint.setTextSize(h2 * 0.022f);

        shieldRadius = arenaRadius * 0.28f;
        shieldRect.set(cx - shieldRadius, cy - shieldRadius,
                cx + shieldRadius, cy + shieldRadius);
        shieldPaint.setStrokeWidth(arenaRadius * 0.05f);
        shieldGlowPaint.setStrokeWidth(arenaRadius * 0.12f);     // NEW (Step 17)
        shieldShinePaint.setStrokeWidth(arenaRadius * 0.012f);   // NEW (Step 17)

        pulseRadius = arenaRadius * 0.035f;

        popupPaint.setTextSize(arenaRadius * 0.12f);
        bannerPaint.setTextSize(arenaRadius * 0.22f);

        float hudSize = h2 * 0.03f;
        margin = w * 0.05f;
        hudTop = h2 * 0.06f;
        lifeRadius = w * 0.02f;
        scorePaint.setTextSize(hudSize);
        levelPaint.setTextSize(hudSize);
        comboPaint.setTextSize(hudSize * 0.8f);

        arenaRect.set(cx - arenaRadius, cy - arenaRadius,
                cx + arenaRadius, cy + arenaRadius);
        ringPaint.setStrokeWidth(arenaRadius * 0.012f);
        arenaGlowPaint.setStrokeWidth(arenaRadius * 0.07f);

        // NEW (Step 17): joystick aur FLIP ki jagah aur size
        float ctrlY = h2 * 0.855f;
        joyBaseR = w * 0.15f;
        joyKnobR = joyBaseR * 0.42f;
        joyHitR = joyBaseR * 1.4f;
        joyCx = w * 0.24f;
        joyCy = ctrlY;
        knobX = joyCx;
        knobY = joyCy;
        joyPointerId = -1;
        joyActive = false;

        flipR = w * 0.11f;
        flipHitR = flipR * 1.4f;
        flipCx = w * 0.76f;
        flipCy = ctrlY;

        joyRingPaint.setStrokeWidth(Math.max(3f, w * 0.004f));
        flipRingPaint.setStrokeWidth(Math.max(3f, w * 0.004f));
        flipTextPaint.setTextSize(flipR * 0.36f);

        for (int i = 0; i < SPOKE_COUNT; i++) {
            float a = i * TWO_PI / SPOKE_COUNT;
            float cs = (float) Math.cos(a);
            float sn = (float) Math.sin(a);
            int k = i * 4;
            spokes[k] = cx + cs * arenaRadius * 0.3f;
            spokes[k + 1] = cy + sn * arenaRadius * 0.3f;
            spokes[k + 2] = cx + cs * arenaRadius;
            spokes[k + 3] = cy + sn * arenaRadius;
        }

        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = rnd.nextFloat() * w;
            starY[i] = rnd.nextFloat() * h2;
            starLayer[i] = rnd.nextInt(3);
            starPhase[i] = rnd.nextFloat() * TWO_PI;
        }

        Bitmap bmp = Bitmap.createBitmap(w, h2, Bitmap.Config.ARGB_8888);
        Canvas bc = new Canvas(bmp);
        bc.drawColor(bgColor);

        float bigR = Math.max(w, h2) * 0.8f;
        bgPaint.setShader(new RadialGradient(cx, cy, bigR,
                new int[]{0xFF18203A, bgColor},
                null, Shader.TileMode.CLAMP));
        bc.drawRect(0, 0, w, h2, bgPaint);

        vignettePaint.setShader(new RadialGradient(cx, cy, Math.max(w, h2) * 0.75f,
                new int[]{0x00000000, 0x00000000, 0xB3000000},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        bc.drawRect(0, 0, w, h2, vignettePaint);

        bgBitmap = bmp;
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder h) {
    }

    // =====================================================
    //  Touch input: joystick (shield ghumao) + FLIP button (polarity badlo)
    // =====================================================
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        int idx = event.getActionIndex();

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                int id = event.getPointerId(idx);
                float x = event.getX(idx);
                float y = event.getY(idx);

                if (joyPointerId == -1 && dist2(x, y, joyCx, joyCy) <= joyHitR * joyHitR) {
                    joyPointerId = id;
                    joyActive = true;
                    updateJoystick(x, y);
                } else if (dist2(x, y, flipCx, flipCy) <= flipHitR * flipHitR) {
                    shieldCyan = !shieldCyan;
                    flipAnim = FLIP_ANIM_TIME;
                    performClick();
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (joyPointerId != -1) {
                    int j = event.findPointerIndex(joyPointerId);
                    if (j >= 0) {
                        updateJoystick(event.getX(j), event.getY(j));
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP: {
                if (event.getPointerId(idx) == joyPointerId) {
                    releaseJoystick();
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                releaseJoystick();
                return true;
            }
        }
        return true;
    }

    private static float dist2(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return dx * dx + dy * dy;
    }

    // Knob ungli ke peeche chalta hai (base ke andar rehta hai), aur shield ka zaviya set hota hai
    private void updateJoystick(float x, float y) {
        float dx = x - joyCx;
        float dy = y - joyCy;
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        if (d > joyBaseR) {
            dx *= joyBaseR / d;
            dy *= joyBaseR / d;
            d = joyBaseR;
        }
        knobX = joyCx + dx;
        knobY = joyCy + dy;

        if (d > joyBaseR * 0.18f) {                  // dead zone: chhoti harkat ignore
            shieldAngle = (float) Math.atan2(dy, dx);
        }
    }

    // Ungli uthne par knob beech mein wapas, shield apni aakhri jagah par rehta hai
    private void releaseJoystick() {
        joyPointerId = -1;
        joyActive = false;
        knobX = joyCx;
        knobY = joyCy;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}