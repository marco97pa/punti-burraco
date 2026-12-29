package com.marco97pa.puntiburraco;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Application entry point.
 *
 * Applies the user-selected theme (Light / Dark / Follow system) as early as
 * possible: in Application.onCreate(), before any Activity, window or view is
 * created. Previously the night mode was only applied in
 * MainActivity.onCreate(); on a cold start that was too late, because the
 * process, the starting window and the early resources had already been
 * resolved against the *system* configuration. When the saved app theme did
 * not match the device theme, the mismatched palette stuck around until the
 * user manually toggled the theme (which forces a full recreation).
 * Setting the default night mode here guarantees the app is born in the
 * correct day/night palette, and it also covers every other entry point
 * (Settings activity launched from system settings, shares, etc.).
 */
public class PuntiBurracoApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        applySavedTheme(this);
    }

    /**
     * Maps the saved "theme" preference to an AppCompat night mode and
     * applies it app-wide. Shared with MainActivity so there is a single
     * source of truth.
     */
    public static void applySavedTheme(Context context) {
        /* On Android 10+ (API > P) the default choice is to follow the
         * system; on older releases there is no reliable system dark mode,
         * so the default stays Light. */
        boolean followSystemDefault = Build.VERSION.SDK_INT > Build.VERSION_CODES.P;
        String defaultTheme = followSystemDefault ? "system" : "light";

        SharedPreferences sp = PreferenceManager.getDefaultSharedPreferences(
                context.getApplicationContext());

        switch (sp.getString("theme", defaultTheme)) {
            case "light":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case "dark":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case "system":
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(followSystemDefault
                        ? AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                        : AppCompatDelegate.MODE_NIGHT_NO);
                break;
        }
    }
}
