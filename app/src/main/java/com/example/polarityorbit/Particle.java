package com.example.polarityorbit;

public class Particle {

    public boolean active;
    public float x, y;       // position
    public float vx, vy;     // velocity (pixels per second)
    public float life;       // bacha hua waqt (seconds)
    public float maxLife;    // shuru ka waqt, fade nikalne ke liye
    public int color;

    public void spawn(float x, float y, float vx, float vy, float life, int color) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.life = life;
        this.maxLife = life;
        this.color = color;
        this.active = true;
    }

    public void update(float dt) {
        x += vx * dt;
        y += vy * dt;
        life -= dt;
        if (life <= 0f) {
            active = false;
        }
    }

    // 1.0 se 0.0 tak, drawing mein alpha ke liye
    public float alpha() {
        return life / maxLife;
    }
}