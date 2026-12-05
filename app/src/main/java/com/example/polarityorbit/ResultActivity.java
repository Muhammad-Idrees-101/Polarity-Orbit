package com.example.polarityorbit;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    private EditText etName;
    private Button btnSave, btnLeaderboard;
    private TextView tvStatus;

    private int score;
    private int level;
    private boolean saved = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        score = getIntent().getIntExtra(GameActivity.EXTRA_SCORE, 0);
        level = getIntent().getIntExtra(GameActivity.EXTRA_LEVEL, 1);

        TextView tvScore = findViewById(R.id.tvScore);
        TextView tvLevel = findViewById(R.id.tvLevel);
        tvStatus = findViewById(R.id.tvStatus);
        etName = findViewById(R.id.etName);
        btnSave = findViewById(R.id.btnSave);
        btnLeaderboard = findViewById(R.id.btnLeaderboard);
        Button btnPlayAgain = findViewById(R.id.btnPlayAgain);
        Button btnMenu = findViewById(R.id.btnMenu);

        tvScore.setText(getString(R.string.result_score, score));
        tvLevel.setText(getString(R.string.result_level, level));

        // Score top 10 mein aata hai? Aata hai to naam likhne ka option, warna sirf message
        if (LeaderboardManager.qualifies(this, score)) {
            tvStatus.setText(R.string.result_new_entry);
        } else {
            tvStatus.setText(R.string.result_not_qualified);
            etName.setVisibility(View.GONE);
            btnSave.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(v -> saveScore());

        // Keyboard ka "Done" dabane par bhi save ho
        etName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                saveScore();
                return true;
            }
            return false;
        });

        btnLeaderboard.setOnClickListener(v ->
                startActivity(new Intent(this, LeaderboardActivity.class)));

        btnPlayAgain.setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
            finish();
        });

        btnMenu.setOnClickListener(v -> finish());
    }

    private void saveScore() {
        if (saved) return;          // do dafa save na ho
        saved = true;

        LeaderboardManager.add(this, etName.getText().toString(), score, level);

        hideKeyboard();
        etName.setVisibility(View.GONE);
        btnSave.setVisibility(View.GONE);
        tvStatus.setText(R.string.result_saved);
        btnLeaderboard.setVisibility(View.VISIBLE);
    }

    private void hideKeyboard() {
        InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etName.getWindowToken(), 0);
        }
    }
}