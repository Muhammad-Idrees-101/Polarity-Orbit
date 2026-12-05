package com.example.polarityorbit;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    // ResultActivity inhi naamon se data nikalti hai
    public static final String EXTRA_SCORE = "extra_score";
    public static final String EXTRA_LEVEL = "extra_level";

    private static final long RESULT_DELAY_MS = 1500;   // "GAME OVER" dikhne ka waqt

    private GameView gameView;
    private View pauseOverlay;
    private Button btnPause;

    private boolean paused = false;
    private boolean gameOverHandled = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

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

        setContentView(R.layout.activity_game);

        gameView = findViewById(R.id.gameView);
        pauseOverlay = findViewById(R.id.pauseOverlay);
        btnPause = findViewById(R.id.btnPause);
        Button btnResume = findViewById(R.id.btnResume);
        Button btnQuit = findViewById(R.id.btnQuit);

        // onGameOver game thread se aata hai, isliye UI thread par bhejte hain
        gameView.setGameListener((score, levelReached) ->
                runOnUiThread(() -> onGameOver(score, levelReached)));

        btnPause.setOnClickListener(v -> pauseGame());
        btnResume.setOnClickListener(v -> resumeGame());
        btnQuit.setOnClickListener(v -> finish());

        // Back button: pause aur resume badalta hai
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (gameOverHandled) return;
                if (paused) {
                    resumeGame();
                } else {
                    pauseGame();
                }
            }
        });
    }

    // =====================================================
    //  Pause / Resume
    // =====================================================
    private void pauseGame() {
        paused = true;
        gameView.pause();
        pauseOverlay.setVisibility(View.VISIBLE);
    }

    private void resumeGame() {
        paused = false;
        pauseOverlay.setVisibility(View.GONE);
        gameView.resume();
    }

    // =====================================================
    //  Game over
    // =====================================================
    private void onGameOver(int score, int levelReached) {
        if (gameOverHandled) return;
        gameOverHandled = true;
        btnPause.setVisibility(View.GONE);

        // Thori der "GAME OVER" aur sparks nazar aane do, phir result screen
        handler.postDelayed(() -> openResult(score, levelReached), RESULT_DELAY_MS);
    }

    private void openResult(int score, int levelReached) {
        gameView.pause();
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(EXTRA_SCORE, score);
        intent.putExtra(EXTRA_LEVEL, levelReached);
        startActivity(intent);
        finish();
    }

    // =====================================================
    //  Android lifecycle
    // =====================================================
    @Override
    protected void onResume() {
        super.onResume();
        if (!paused) {
            gameView.resume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // App background mein gayi: game rukta hai, aur wapas aane par pause menu milta hai
        if (!gameOverHandled) {
            paused = true;
            pauseOverlay.setVisibility(View.VISIBLE);
        }
        gameView.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}