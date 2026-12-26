package com.marco97pa.puntiburraco;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;

/** Structured persistence and presentation conversion for cumulative hand totals. */
public final class HandHistory {
    private HandHistory() { }

    public static List<Entry> parse(String value) {
        if (value == null || value.isEmpty()) return Collections.emptyList();
        List<Entry> entries = new ArrayList<>();
        try {
            JSONArray rows = new JSONArray(value);
            for (int row = 0; row < rows.length(); row++) {
                JSONArray totalsJson = rows.getJSONArray(row);
                List<Integer> totals = new ArrayList<>();
                for (int column = 0; column < totalsJson.length(); column++) {
                    totals.add(totalsJson.getInt(column));
                }
                if (!totals.isEmpty()) entries.add(new Entry(totals));
            }
        } catch (JSONException ignored) {
            // The former HTML persistence format is intentionally unsupported.
        }
        return entries;
    }

    public static String append(String value, int... totals) {
        List<Entry> entries = new ArrayList<>(parse(value));
        List<Integer> row = new ArrayList<>();
        for (int total : totals) row.add(total);
        entries.add(new Entry(row));
        return serialize(entries);
    }

    public static String withoutLast(String value) {
        List<Entry> entries = new ArrayList<>(parse(value));
        if (!entries.isEmpty()) {
            entries.remove(entries.size() - 1);
        }
        return serialize(entries);
    }

    public static String serialize(List<Entry> entries) {
        JSONArray rows = new JSONArray();
        for (Entry entry : entries) {
            JSONArray totals = new JSONArray();
            for (int total : entry.getTotals()) totals.put(total);
            rows.put(totals);
        }
        return rows.toString();
    }

    public static String asHtml(List<String> playerNames, String value) {
        StringBuilder html = new StringBuilder("<table><tr>");
        for (String playerName : playerNames) {
            html.append("<th>").append(playerName).append("</th>");
        }
        html.append("</tr>");
        for (Entry entry : parse(value)) {
            html.append("<tr>");
            for (int total : entry.getTotals()) html.append("<td>").append(total).append("</td>");
            html.append("</tr>");
        }
        return html.append("</table></body></html>").toString();
    }

    public static final class Entry {
        private final List<Integer> totals;

        Entry(List<Integer> totals) {
            this.totals = Collections.unmodifiableList(new ArrayList<>(totals));
        }

        public List<Integer> getTotals() {
            return totals;
        }
    }
}
