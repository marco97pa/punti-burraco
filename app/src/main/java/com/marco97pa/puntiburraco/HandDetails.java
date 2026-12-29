package com.marco97pa.puntiburraco;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Small helper that binds the Material3 hand-details list used by the
 * winner AlertDialog in the game fragments and by the history bottom sheet.
 * It replaces the old implementation that built an HTML table and loaded
 * it inside a WebView.
 */
public final class HandDetails {
    private HandDetails() { }

    /**
     * Inflates {@link R.layout#dialog_hand_details} and fills it with one
     * Material3 card per hand played so far.
     */
    public static View createDialogView(Activity activity, String historyJson, List<String> playerNames) {
        View view = activity.getLayoutInflater().inflate(R.layout.dialog_hand_details, null);
        RecyclerView list = view.findViewById(R.id.hand_details_list);
        bind(list, historyJson, playerNames);
        // Keep long histories inside the screen: the list never grows taller
        // than half of the display once measured.
        capHeight(list, (int) (activity.getResources().getDisplayMetrics().heightPixels * 0.5));
        return view;
    }

    /** Fills an already-inflated RecyclerView (e.g. inside the history sheet). */
    public static void bind(RecyclerView list, String historyJson, List<String> playerNames) {
        list.setLayoutManager(new LinearLayoutManager(list.getContext()));
        list.setNestedScrollingEnabled(false);
        list.setAdapter(new HandHistoryAdapter(HandHistory.parse(historyJson), playerNames));
    }

    /**
     * Limits the list height the first time it is measured taller than
     * {@code maxHeightPx}, so dialogs and bottom sheets always fit on screen.
     */
    public static void capHeight(final RecyclerView list, final int maxHeightPx) {
        list.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                if (v.getHeight() > maxHeightPx) {
                    v.removeOnLayoutChangeListener(this);
                    ViewGroup.LayoutParams lp = v.getLayoutParams();
                    lp.height = maxHeightPx;
                    v.setLayoutParams(lp);
                }
            }
        });
    }
}
