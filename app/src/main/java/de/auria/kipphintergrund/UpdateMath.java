package de.auria.kipphintergrund;

/** Regeln der Update-Funktion (neu in 0.48). Reines Java, damit checks/UpdateCheck sie ohne Handy prüfen kann. */
final class UpdateMath {
    /** Von selbst höchstens alle 12 Stunden nachsehen, nach einem Fehlschlag nach einer Stunde wieder. */
    static final long INTERVAL_MS = 12 * 3600_000L;
    static final long RETRY_MS = 3600_000L;
    /** Nach „Später“ drei Tage nicht mehr von selbst nach derselben Version fragen. */
    static final long LATER_MS = 3 * 24 * 3600_000L;

    private UpdateMath() {}

    /** Version (versionCode) zum Release-Namen „v0.47.36“: 1000 + Bau, wie in app/build.gradle. -1 = kein gültiger Name. */
    static long versionCode(String tag) {
        if (tag == null || !tag.matches("v\\d{1,3}\\.\\d{1,3}\\.\\d{1,6}")) return -1;
        return 1000 + Long.parseLong(tag.substring(tag.lastIndexOf('.') + 1));
    }

    /** Anzeige: „0.47“ aus „v0.47.36“. */
    static String name(String tag) {
        return tag.substring(1, tag.lastIndexOf('.'));
    }

    /** Letztes Stück der Weiterleitung …/releases/tag/v0.47.36. */
    static String tagFrom(String location) {
        return location == null ? null : location.substring(location.lastIndexOf('/') + 1);
    }

    /** Ist die nächste Suche fällig? Eine zurückgestellte Uhr sperrt die Suche nicht. */
    static boolean due(long now, long next) {
        return now >= next || next - now > INTERVAL_MS;
    }

    /** Von selbst anbieten? Von Hand gesucht wird immer angeboten, wenn es neuer ist. */
    static boolean offer(long found, long installed, boolean manual, long laterVersion, long laterAt, long now) {
        if (found <= installed) return false;
        if (manual || found != laterVersion) return true;
        return now - laterAt >= LATER_MS || now < laterAt;
    }
}
