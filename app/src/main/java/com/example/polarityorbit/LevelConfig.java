package com.example.polarityorbit;

public class LevelConfig {

    public final int level;
    public final float speed;          // arena radius ka hissa per second
    public final float spawnInterval;  // seconds, ek spawn se agle spawn tak
    public final float cyanChance;     // 0..1, cyan pulse aane ka imkan
    public final float groupChance;    // 0..1, ek saath kai pulses aane ka imkan
    public final int maxGroup;         // ek spawn mein zyada se zyada pulses
    public final int target;           // level jeetne ke liye kitne absorb karne hain

    private LevelConfig(int level, float speed, float spawnInterval,
                        float cyanChance, float groupChance, int maxGroup, int target) {
        this.level = level;
        this.speed = speed;
        this.spawnInterval = spawnInterval;
        this.cyanChance = cyanChance;
        this.groupChance = groupChance;
        this.maxGroup = maxGroup;
        this.target = target;
    }

    // Level 1 se 5 ki table
    private static final LevelConfig[] LEVELS = {
            //             lvl  speed  spawn  cyan  group  maxG  target
            new LevelConfig(1,  0.22f, 1.6f, 0.7f, 0.0f,  1,    10),
            new LevelConfig(2,  0.26f, 1.4f, 0.5f, 0.0f,  1,    14),
            new LevelConfig(3,  0.30f, 1.2f, 0.5f, 0.25f, 2,    18),
            new LevelConfig(4,  0.35f, 1.0f, 0.5f, 0.35f, 2,    22),
            new LevelConfig(5,  0.40f, 0.8f, 0.5f, 0.45f, 3,    26),
    };

    public static LevelConfig get(int level) {
        if (level <= LEVELS.length) {
            return LEVELS[level - 1];
        }
        // Level 6+ : endless mode, formula se scaling
        int extra = level - LEVELS.length;
        float speed = Math.min(0.40f * (1f + 0.06f * extra), 0.75f);
        float spawn = Math.max(0.8f - 0.05f * extra, 0.4f);
        int target = 26 + 4 * extra;
        return new LevelConfig(level, speed, spawn, 0.5f, 0.5f, 3, target);
    }
}