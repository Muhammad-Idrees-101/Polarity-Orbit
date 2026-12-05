package com.example.polarityorbit;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        ListView lvScores = findViewById(R.id.lvScores);
        TextView tvEmpty = findViewById(R.id.tvEmpty);
        Button btnBack = findViewById(R.id.btnBack);

        List<ScoreEntry> entries = LeaderboardManager.load(this);
        lvScores.setAdapter(new ScoreAdapter(this, entries));
        lvScores.setEmptyView(tvEmpty);

        btnBack.setOnClickListener(v -> finish());
    }

    // Ek row banane wala adapter
    private static class ScoreAdapter extends ArrayAdapter<ScoreEntry> {

        ScoreAdapter(Context context, List<ScoreEntry> items) {
            super(context, 0, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View row = convertView;
            if (row == null) {
                row = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_score_row, parent, false);
            }

            ScoreEntry e = getItem(position);
            if (e != null) {
                ((TextView) row.findViewById(R.id.tvRank))
                        .setText(String.valueOf(position + 1));
                ((TextView) row.findViewById(R.id.tvName)).setText(e.name);
                ((TextView) row.findViewById(R.id.tvScoreValue))
                        .setText(String.valueOf(e.score));
                ((TextView) row.findViewById(R.id.tvLevelValue))
                        .setText(getContext().getString(R.string.lb_level, e.level));
            }
            return row;
        }
    }
}