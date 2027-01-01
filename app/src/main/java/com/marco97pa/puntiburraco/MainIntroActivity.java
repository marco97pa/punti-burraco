package com.marco97pa.puntiburraco;

import android.Manifest;
import android.graphics.Color;
import androidx.core.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import com.github.appintro.AppIntro;
import com.github.appintro.AppIntroFragment;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class MainIntroActivity extends AppIntro {

    // 1-based slide number of the notifications-permission slide
    // (1: welcome, 2: share, 3: notifications on Android 13+)
    private static final int SLIDE_NOTIFICATIONS = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //IMPORTANT: do NOT call setContentView(), AppIntro handles it

        //Force Light Theme on first startup to address strange colours
        if(getDelegate().getLocalNightMode() != AppCompatDelegate.MODE_NIGHT_NO) {
            getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            recreate();
        }

        //The old intro had no "Skip" button, keep it that way
        setSkipButtonEnabled(false);

        //The bottom bar is always light, so force dark text on the DONE button
        //instead of relying on the themed color (invisible in dark mode)
        setColorDoneText(Color.BLACK);

        //Show the status bar: AppIntro hides it by default (immersive fullscreen)
        showStatusBar(true);

        //Respect the system bars: on Android 15+ the window is edge-to-edge by
        //default, so without this the intro content is overlapped by the status
        //bar (top) and the navigation buttons (bottom). Apply the insets as
        //padding on the content view to get proper top/bottom margins.
        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        //First slide: Welcome
        addSlide(AppIntroFragment.createInstance(
                getString(R.string.app_name),
                getString(R.string.app_description),
                R.mipmap.ic_launcher_foreground,
                R.color.md_primary,
                R.color.md_on_primary,
                R.color.md_on_primary));

        //Second slide: Share with friends
        addSlide(AppIntroFragment.createInstance(
                getString(R.string.action_share),
                getString(R.string.intro_share),
                R.drawable.ic_forum_white,
                R.color.md_primary,
                R.color.md_on_primary,
                R.color.md_on_primary));

        //Ask for Notification permission on Android 13+
        // We actually ignore the response since if the user denies, notification won't be posted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            addSlide(AppIntroFragment.createInstance(
                    getString(R.string.setting_notification),
                    getString(R.string.channel_description),
                    R.drawable.baseline_notifications_active_24,
                    R.color.md_tertiary,
                    R.color.md_on_tertiary,
                    R.color.md_on_tertiary));
            // required = false: if the user denies, they can simply continue
            askForPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    SLIDE_NOTIFICATIONS,
                    false);
        }

        //Personalize / how points are counted
        addSlide(AppIntroFragment.createInstance(
                getString(R.string.intro_personalize),
                getString(R.string.intro_set_input_method),
                R.drawable.cards_playing_outline,
                R.color.md_primary,
                R.color.md_on_primary,
                R.color.md_on_primary));

        //Last slide: choose your favourite input method
        addSlide(InputMethodChooser.newInstance());
    }

    @Override
    protected void onSkipPressed(Fragment currentFragment) {
        super.onSkipPressed(currentFragment);
        finish();
    }

    @Override
    protected void onDonePressed(Fragment currentFragment) {
        super.onDonePressed(currentFragment);
        //MainActivity waits for RESULT_OK to mark the intro as completed
        //(on any other result it treats the intro as cancelled and finishes too)
        setResult(RESULT_OK);
        finish();
    }
}
