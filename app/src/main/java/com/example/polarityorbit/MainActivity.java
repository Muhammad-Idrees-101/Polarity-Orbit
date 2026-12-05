package com.example.polarityorbit;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvBest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Camera cutout ke neeche tak poori screen istemal karo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }

        setContentView(R.layout.activity_main);

        tvBest = findViewById(R.id.tvBest);
        View titleBlock = findViewById(R.id.titleBlock);
        Button btnPlay = findViewById(R.id.btnPlay);
        Button btnLeaderboard = findViewById(R.id.btnLeaderboard);
        Button btnExit = findViewById(R.id.btnExit);

        btnPlay.setOnClickListener(v ->
                startActivity(new Intent(this, GameActivity.class)));

        btnLeaderboard.setOnClickListener(v ->
                startActivity(new Intent(this, LeaderboardActivity.class)));

        btnExit.setOnClickListener(v -> finish());

        // Ek ke baad ek fade in aur halka sa upar uthna
        animateIn(titleBlock, 0);
        animateIn(btnPlay, 250);
        animateIn(btnLeaderboard, 350);
        animateIn(btnExit, 450);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBest();       // game se wapas aane par naya best score nazar aaye
    }

    private void updateBest() {
        List<ScoreEntry> list = LeaderboardManager.load(this);
        if (list.isEmpty()) {
            tvBest.setVisibility(View.GONE);
        } else {
            tvBest.setText(getString(R.string.menu_best, list.get(0).score));
            tvBest.setVisibility(View.VISIBLE);
        }
    }

    private void animateIn(View v, long delayMs) {
        float shift = 24f * getResources().getDisplayMetrics().density;
        v.setAlpha(0f);
        v.setTranslationY(shift);
        v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(450)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }
}