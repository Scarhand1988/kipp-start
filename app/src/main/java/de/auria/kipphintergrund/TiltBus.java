package de.auria.kipphintergrund;

import android.os.SystemClock;

/**
 * Verbindet Hintergrund und eigenen Startbildschirm (neu in 0.12). Beide laufen im selben Prozess und
 * im Haupt-Thread: Der Hintergrund meldet bei jedem gezeichneten Bild, wie stark gerade gekippt wird,
 * und der Startbildschirm lässt Symbole, Widgets und Dock im selben Bildtakt mit verschwimmen.
 * Ab 0.21 zeichnet der Hintergrund im eigenen Thread: publish() darf aus jedem Thread kommen,
 * der Listener wird immer im Haupt-Thread aufgerufen (gebündelt, höchstens einmal pro Nachricht).
 */
final class TiltBus {
    interface Listener {
        /** soft = Kipp-Unschärfe 0 … 1, dark = Abdunklung 0 … 1, unlock = Entsperr-Animation 1 → 0. */
        void onTilt(float soft, float dark, float unlock);
    }

    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final java.util.concurrent.atomic.AtomicBoolean pending = new java.util.concurrent.atomic.AtomicBoolean();
    private static volatile Listener listener;
    private static volatile float soft;
    private static volatile float dark;
    private static volatile float unlock;
    /** 0.30: Neigungsrichtung -1 … 1 (für den Tiefen-Effekt der Symbole). */
    private static volatile float dirX;
    private static volatile float dirY;
    /** 0.49: Lage der feststehenden Ebene (Plane3d), Bogenmaß; 0/0 = liegt auf dem Display. */
    private static volatile float planeX;
    private static volatile float planeY;
    private static volatile long lastPublish;
    /** 0.45: Kipp-Effekt auf fremdem Startbildschirm (Bedienungshilfe PixelTiltService) – zweiter Empfänger. */
    private static volatile Listener overlay;
    private static final Runnable deliver = () -> {
        pending.set(false);
        Listener l = listener;
        if (l != null) l.onTilt(soft, dark, unlock);
        Listener o = overlay;
        if (o != null) o.onTilt(soft, dark, unlock);
    };

    private TiltBus() {}

    static synchronized void publish(float newSoft, float newDark, float newUnlock) {
        publish(newSoft, newDark, newUnlock, 0f, 0f);
    }

    static synchronized void publish(float newSoft, float newDark, float newUnlock, float newDirX, float newDirY) {
        publish(newSoft, newDark, newUnlock, newDirX, newDirY, 0f, 0f);
    }

    static synchronized void publish(float newSoft, float newDark, float newUnlock, float newDirX, float newDirY,
                                     float newPlaneX, float newPlaneY) {
        lastPublish = SystemClock.uptimeMillis();
        if (Math.abs(newSoft - soft) < .002f && Math.abs(newDark - dark) < .002f && Math.abs(newUnlock - unlock) < .002f
                && Math.abs(newDirX - dirX) < .004f && Math.abs(newDirY - dirY) < .004f
                && newPlaneX == planeX && newPlaneY == planeY
                && !(newUnlock == 0 && unlock != 0) && !(newSoft == 0 && soft != 0)) {
            return;
        }
        soft = newSoft;
        dark = newDark;
        unlock = newUnlock;
        dirX = newDirX;
        dirY = newDirY;
        planeX = newPlaneX;
        planeY = newPlaneY;
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            Listener l = listener;
            if (l != null) l.onTilt(soft, dark, unlock);
            Listener o = overlay;
            if (o != null) o.onTilt(soft, dark, unlock);
        } else if (pending.compareAndSet(false, true)) {
            MAIN.post(deliver);
        }
    }

    // Launcher und aktiver Live-Hintergrund teilen sich den Hauptthread.
    private static volatile Listener visibleHome;
    private static int sheetLevel;
    private static final java.util.ArrayList<Runnable> homeObservers = new java.util.ArrayList<>();

    static void setHomeVisible(Listener home, boolean visible) {
        if (visible == (visibleHome == home)) return;
        visibleHome = visible ? home : null;
        sheetLevel = 0;
        notifyHomeObservers();
    }

    static boolean homeVisible() { return visibleHome != null; }
    static int sheetLevel() { return sheetLevel; }

    static void setSheetLevel(Listener home, int level) {
        if (visibleHome != home || sheetLevel == level) return;
        sheetLevel = level;
        notifyHomeObservers();
    }

    static void resetSheetLevel() {
        if (sheetLevel == 0) return;
        sheetLevel = 0;
        notifyHomeObservers();
    }

    private static void notifyHomeObservers() {
        for (Runnable observer : homeObservers) observer.run();
    }

    static void addHomeObserver(Runnable observer) { homeObservers.add(observer); }
    static void removeHomeObserver(Runnable observer) { homeObservers.remove(observer); }

    private static Runnable neutral;
    private static Runnable settle;

    /** 0.50: Berührung des Startbildschirms – der Hintergrund nimmt die jetzige Haltung weich als gerade. */
    static void setSettleHandler(Runnable handler) { settle = handler; }

    static void clearSettleHandler(Runnable handler) {
        if (settle == handler) settle = null;
    }

    static void requestSettle() {
        if (settle != null) settle.run();
    }

    /** 0.17: Der Hintergrund meldet hier, wie er die jetzige Haltung als „gerade“ übernimmt. */
    static void setNeutralHandler(Runnable handler) {
        neutral = handler;
    }

    static void clearNeutralHandler(Runnable handler) {
        if (neutral == handler) neutral = null;
    }

    /** Jetzige Haltung als gerade setzen; false, wenn der Kipp-Hintergrund gerade nicht läuft. */
    static boolean requestNeutral() {
        if (neutral == null) return false;
        neutral.run();
        return true;
    }

    static void setListener(Listener l) {
        listener = l;
        if (l != null) l.onTilt(soft, dark, unlock);
    }

    static void clearListener(Listener l) {
        if (listener == l) listener = null;
    }

    // 0.45: Zustand des Kipp-Hintergrunds für den Pixel-Launcher-Modus (nur der echte Hintergrund, keine Vorschau)
    private static volatile boolean wallVisible;
    private static volatile float wallZoom;
    private static volatile long wallChange;
    private static volatile String wallReason = "-";

    /** Hintergrund sichtbar/unsichtbar (z. B. App vorne). */
    static void setWallpaperVisible(boolean visible) {
        wallVisible = visible;
        wallpaperChanged(visible ? "sichtbar" : "verdeckt");
    }

    /** Zoom des Hintergrunds: 0 = Startbildschirm in Ruhe, größer = Benachrichtigungen, Übersicht, App öffnet. */
    static void setWallpaperZoom(float zoom) {
        boolean moved = Math.abs(zoom - wallZoom) > .01f;
        wallZoom = zoom;
        if (moved) wallpaperChanged("Zoom");
    }

    /** Seitenwechsel, Zoom, Sichtbarkeit: der Startbildschirm sieht gleich anders aus als auf dem letzten Foto. */
    static void wallpaperChanged(String reason) {
        wallChange = SystemClock.uptimeMillis();
        wallReason = reason;
        Listener o = overlay;
        if (o != null && pending.compareAndSet(false, true)) MAIN.post(deliver);
    }

    static boolean wallpaperVisible() { return wallVisible; }
    static float wallpaperZoom() { return wallZoom; }
    static long wallpaperChange() { return wallChange; }
    static String wallpaperChangeReason() { return wallReason; }

    static void setOverlayListener(Listener l) {
        overlay = l;
    }

    static void clearOverlayListener(Listener l) {
        if (overlay == l) overlay = null;
    }

    /** Wie lange der Hintergrund nichts mehr gemeldet hat (Millisekunden). */
    static long silence() {
        return SystemClock.uptimeMillis() - lastPublish;
    }

    static float soft() { return soft; }

    static float dark() { return dark; }

    static float unlock() { return unlock; }

    static float dirX() { return dirX; }

    static float dirY() { return dirY; }

    static float planeX() { return planeX; }

    static float planeY() { return planeY; }
}
