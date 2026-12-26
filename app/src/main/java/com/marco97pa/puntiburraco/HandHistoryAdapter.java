package com.marco97pa.puntiburraco;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public final class HandHistoryAdapter extends RecyclerView.Adapter<HandHistoryAdapter.ViewHolder> {
    private final List<HandHistory.Entry> entries;
    private final List<String> playerNames;

    public HandHistoryAdapter(List<HandHistory.Entry> entries, List<String> playerNames) {
        this.entries = entries;
        this.playerNames = playerNames;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hand_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HandHistory.Entry entry = entries.get(position);
        holder.title.setText(holder.itemView.getContext().getString(R.string.hand_number, position + 1));
        StringBuilder totals = new StringBuilder();
        for (int i = 0; i < entry.getTotals().size(); i++) {
            if (i > 0) totals.append("   •   ");
            String name = i < playerNames.size() ? playerNames.get(i) : "";
            totals.append(name).append(": ").append(entry.getTotals().get(i));
        }
        holder.totals.setText(totals);
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView totals;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.hand_title);
            totals = itemView.findViewById(R.id.hand_totals);
        }
    }
}
