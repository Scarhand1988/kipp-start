package de.auria.kipphintergrund;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Oft gestartete Apps für die obere Reihe der App-Übersicht (neu in 0.50). Zählt nur Starts aus Kipp-Start selbst.
 * Bleibt auf dem Handy: eigener Speicher, nicht in der Sicherung.
 */
final class LaunchStats {
    private LaunchStats() {}

    private static SharedPreferences store(Context context) {
        return context.getSharedPreferences("launches", Context.MODE_PRIVATE);
    }

    static void count(Context context, ComponentName component) {
        if (component == null) return;
        SharedPreferences p = store(context);
        long now = System.currentTimeMillis();
        String key = component.flattenToString();
        SharedPreferences.Editor editor = p.edit().putString(key, (score(p.getString(key, null), now) + 1f) + "|" + now);
        for (Map.Entry<String, ?> e : p.getAll().entrySet()) {
            if (!key.equals(e.getKey()) && score(String.valueOf(e.getValue()), now) < .05f) editor.remove(e.getKey());
        }
        editor.apply();
    }

    static List<AppIndex.App> top(Context context, AppIndex index, int max) {
        long now = System.currentTimeMillis();
        Map<String, Float> scores = new HashMap<>();
        for (Map.Entry<String, ?> e : store(context).getAll().entrySet()) {
            scores.put(e.getKey(), score(String.valueOf(e.getValue()), now));
        }
        List<String> keys = new ArrayList<>(scores.keySet());
        Collections.sort(keys, (a, b) -> {
            int c = Float.compare(scores.get(b), scores.get(a));
            return c != 0 ? c : a.compareTo(b);
        });
        List<AppIndex.App> apps = new ArrayList<>();
        for (String key : keys) {
            AppIndex.App app = index.get(ComponentName.unflattenFromString(key));
            if (app != null) apps.add(app);
            if (apps.size() == max) break;
        }
        return apps;
    }

    private static float score(String value, long now) {
        if (value == null) return 0f;
        int cut = value.indexOf('|');
        if (cut <= 0) return 0f;
        try {
            return LauncherMath.launchScore(Float.parseFloat(value.substring(0, cut)), now - Long.parseLong(value.substring(cut + 1)));
        } catch (NumberFormatException e) {
            return 0f;
        }
    }
}
