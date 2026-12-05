package com.example.polarityorbit;

public class Pulse {

    public boolean active;
    public boolean cyan;     // true = cyan, false = magenta
    public float angle;      // core ke gird kis zaviye par hai (radians)
    public float dist;       // core se kitni door hai (pixels)

    public void spawn(float angle, float dist, boolean cyan) {
        this.angle = angle;
        this.dist = dist;
        this.cyan = cyan;
        this.active = true;
    }

    // Pulse core ki taraf barhta hai, yani dist kam hoti hai
    public void update(float dt, float speedPx) {
        dist -= speedPx * dt;
    }
}