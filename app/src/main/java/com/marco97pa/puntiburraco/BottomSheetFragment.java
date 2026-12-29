package com.marco97pa.puntiburraco;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class BottomSheetFragment extends BottomSheetDialogFragment {

    public interface HandHistoryListener {
        void deleteLastHand();
    }

    private List<HandHistory.Entry> entries;
    private HandHistoryAdapter adapter;
    private MaterialButton deleteLastHand;

    public BottomSheetFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_bottom_sheet_dialog, container, false);

        Bundle args = getArguments();
        String history = args == null ? "" : args.getString("history", "");
        ArrayList<String> players = args == null ? new ArrayList<>()
                : args.getStringArrayList("players");
        if (players == null) players = new ArrayList<>();
        entries = new ArrayList<>(HandHistory.parse(history));

        RecyclerView list = view.findViewById(R.id.hand_history_list);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HandHistoryAdapter(entries, players);
        list.setAdapter(adapter);

        deleteLastHand = view.findViewById(R.id.delete_last_hand);
        deleteLastHand.setEnabled(!entries.isEmpty());
        deleteLastHand.setOnClickListener(v -> confirmDeleteLastHand());
        return view;
    }

    private void confirmDeleteLastHand() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_last_hand)
                .setMessage(R.string.delete_last_hand_message)
                .setNegativeButton(R.string.ko, null)
                .setPositiveButton(R.string.dialog_delete, (dialog, which) -> {
                    if (getParentFragment() instanceof HandHistoryListener) {
                        ((HandHistoryListener) getParentFragment()).deleteLastHand();
                    }
                    dismiss();
                })
                .show();
    }

    /*
        HUGE FIX: On tablets and high density screens in landscape mode, the Bottom Sheet Fragment was not fully expanded
        This solution is provided by https://medium.com/@OguzhanAlpayli/bottom-sheet-dialog-fragment-expanded-full-height-65b725c8309
     */
    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        view.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
                if (dialog == null) return;
                FrameLayout bottomSheet = (FrameLayout) dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                if (bottomSheet == null) return;
                BottomSheetBehavior behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setPeekHeight(0);
            }
        });
    }
}
