package com.example.polarityorbit;

public class ScorePopup {

    public boolean active;
    public float x, y;
    public String text;
    public float life;
    public float maxLife;
    public int color;

    public void spawn(float x, float y, String text, int color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
        this.maxLife = 0.8f;
        this.life = maxLife;
        this.active = true;
    }

    public void update(float dt) {
        y -= 60f * dt;   // upar ki taraf tairta hai
        life -= dt;
        if (life <= 0f) {
            active = false;
        }
    }

    public float alpha() {
        return life / maxLife;
    }
}