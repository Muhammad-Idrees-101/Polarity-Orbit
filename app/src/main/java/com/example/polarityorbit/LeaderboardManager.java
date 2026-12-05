package com.example.polarityorbit;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardManager {

    public static final int MAX_ENTRIES = 10;
    public static final int MAX_NAME_LENGTH = 8;

    private static final String PREFS_NAME = "polarity_orbit_prefs";
    private static final String KEY_BOARD = "leaderboard";

    private LeaderboardManager() {
        // sirf static methods hain, object banane ki zaroorat nahi
    }

    // ---------------------------------------------
    //  Load: sorted list wapas deta hai (khali ho sakti hai)
    // ---------------------------------------------
    public static List<ScoreEntry> load(Context context) {
        List<ScoreEntry> list = new ArrayList<>();

        String json = prefs(context).getString(KEY_BOARD, null);
        if (json == null) return list;

        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                list.add(new ScoreEntry(
                        o.getString("name"),
                        o.getInt("score"),
                        o.getInt("level")));
            }
        } catch (JSONException e) {
            // Data kharab ho to crash nahi, khali board se shuru
            list.clear();
        }

        sort(list);
        return list;
    }

    // ---------------------------------------------
    //  Add: naya score judta hai, sort aur trim hota hai, phir save
    // ---------------------------------------------
    public static void add(Context context, String rawName, int score, int level) {
        List<ScoreEntry> list = load(context);
        list.add(new ScoreEntry(cleanName(context, rawName), score, level));

        sort(list);
        while (list.size() > MAX_ENTRIES) {
            list.remove(list.size() - 1);
        }
        save(context, list);
    }

    // ---------------------------------------------
    //  Kya yeh score top 10 mein aayega?
    // ---------------------------------------------
    public static boolean qualifies(Context context, int score) {
        if (score <= 0) return false;
        List<ScoreEntry> list = load(context);
        if (list.size() < MAX_ENTRIES) return true;
        return score > list.get(list.size() - 1).score;
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY_BOARD).apply();
    }

    // ---------------------------------------------
    //  Andar ke helpers
    // ---------------------------------------------
    private static void save(Context context, List<ScoreEntry> list) {
        JSONArray arr = new JSONArray();
        try {
            for (ScoreEntry e : list) {
                JSONObject o = new JSONObject();
                o.put("name", e.name);
                o.put("score", e.score);
                o.put("level", e.level);
                arr.put(o);
            }
        } catch (JSONException ex) {
            return;     // kuch ghalat ho to purana data surakshit rahe
        }
        prefs(context).edit().putString(KEY_BOARD, arr.toString()).apply();
    }

    private static void sort(List<ScoreEntry> list) {
        Collections.sort(list, (a, b) -> {
            int byScore = Integer.compare(b.score, a.score);   // bada score upar
            if (byScore != 0) return byScore;
            return Integer.compare(b.level, a.level);         // barabar ho to bada level upar
        });
    }

    // Naam saaf karna: khali ho to "YOU", lambai 8 tak, capital letters
    private static String cleanName(Context context, String raw) {
        String name = raw == null ? "" : raw.trim();
        if (name.isEmpty()) {
            return context.getString(R.string.default_tag);
        }
        if (name.length() > MAX_NAME_LENGTH) {
            name = name.substring(0, MAX_NAME_LENGTH);
        }
        return name.toUpperCase();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}