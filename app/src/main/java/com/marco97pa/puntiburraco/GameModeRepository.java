package com.marco97pa.puntiburraco;

import android.content.Context;
import android.content.SharedPreferences;

/** Persistent source of truth for the currently selected scoring mode. */
public final class GameModeRepository {
    private static final String PREFERENCES = "scoring_navigation";
    private static final String KEY_MODE = "selected_mode";
    private final SharedPreferences preferences;

    public GameModeRepository(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public int loadMode() {
        return sanitize(preferences.getInt(KEY_MODE, GameModeViewModel.TWO_PLAYERS));
    }

    public void saveMode(int mode) {
        preferences.edit().putInt(KEY_MODE, sanitize(mode)).apply();
    }

    static int sanitize(int mode) {
        return mode == GameModeViewModel.THREE_PLAYERS || mode == GameModeViewModel.FOUR_PLAYERS
                ? mode : GameModeViewModel.TWO_PLAYERS;
    }
}
