package de.auria.kipphintergrund;

/**
 * Reihenfolge hinter dem Knopf „Effekt aktivieren“ (neu in 0.47). Reines Java, damit checks/ActivationCheck sie ohne
 * Handy prüfen kann.
 *
 * Erst das Foto, dann der Startbildschirm, zuletzt der Hintergrund: Nach dem Festlegen des Hintergrunds springt Android
 * je nach Gerät direkt zum Startbildschirm – dann ist das schon Kipp-Start und der Effekt läuft.
 */
final class Activation {
    static final int PHOTO = 0;
    static final int HOME = 1;
    static final int WALLPAPER = 2;
    static final int DONE = 3;

    /** Schneller kann niemand ablehnen: Android hat das Fenster gar nicht gezeigt (früher „Nicht mehr fragen“). */
    static final long BLOCKED_MS = 400;

    private Activation() {}

    static int next(boolean photo, boolean home, boolean wallpaper) {
        if (!photo) return PHOTO;
        if (!home) return HOME;
        if (!wallpaper) return WALLPAPER;
        return DONE;
    }

    /** Läuft der Effekt? Schalter an, Foto da, beides in Android festgelegt. */
    static boolean active(boolean photo, boolean home, boolean wallpaper, boolean switches) {
        return switches && next(photo, home, wallpaper) == DONE;
    }

    /** Zeile über dem Knopf: was noch fehlt. */
    static String status(boolean photo, boolean home, boolean wallpaper, boolean switches) {
        if (active(photo, home, wallpaper, switches)) return "Effekt ist aktiv";
        StringBuilder missing = new StringBuilder();
        if (!photo) add(missing, "Foto");
        if (!home) add(missing, "Startbildschirm");
        if (!wallpaper) add(missing, "Hintergrund");
        if (!switches) add(missing, "Schalter in der App");
        return "Es fehlt noch: " + missing;
    }

    private static void add(StringBuilder list, String part) {
        if (list.length() > 0) list.append(", ");
        list.append(part);
    }

    /** Wurde die Startbildschirm-Frage von Android ungezeigt abgelehnt? Dann hilft nur die Auswahl in den Einstellungen. */
    static boolean blocked(long askedAt, long answeredAt) {
        return answeredAt - askedAt < BLOCKED_MS;
    }
}
