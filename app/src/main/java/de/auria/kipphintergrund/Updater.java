package de.auria.kipphintergrund;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Update-Funktion (neu in 0.48, nach dem Vorbild von Sunrise Clock): fragt die neueste Version unter GitHub-Releases ab,
 * lädt Kipp-Start.apk und übergibt sie dem Android-Installer. Android fragt vor dem Installieren selbst nach und nimmt
 * nur eine APK mit demselben Signierschlüssel an. Gesendet wird nichts außer der Anfrage selbst.
 * Verbindungen sind in res/xml/network_security.xml auf GitHub beschränkt.
 */
final class Updater {
    static final String AUTO = "auto";
    static final String ACTION_STATUS = "de.auria.kipphintergrund.UPDATE_STATUS";
    private static final String API = "https://api.github.com/repos/Scarhand1988/kipp-start/releases/latest";
    /** Zweiter Weg ohne API: Im Mobilfunk teilen sich viele Handys eine Adresse, dann lehnt die API ab. */
    private static final String PAGE = "https://github.com/Scarhand1988/kipp-start/releases/latest";
    private static final String DOWNLOAD = "https://github.com/Scarhand1988/kipp-start/releases/download/";
    private static final String APK_NAME = "Kipp-Start.apk";
    private static final String NEXT = "next_check";
    private static final String LATER_VERSION = "later_version";
    private static final String LATER_AT = "later_at";

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static boolean busy;
    private static WeakReference<Activity> front = new WeakReference<>(null);
    /** Android-Nachfrage, die kam, während die App nicht vorne war. */
    private static Intent waiting;

    private Updater() {}

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("update", Context.MODE_PRIVATE);
    }

    /** Aus onResume: wartende Nachfrage zeigen, sonst bei Bedarf still nachsehen. */
    static void resumed(Activity activity) {
        front = new WeakReference<>(activity);
        if (waiting != null) {
            Intent confirm = waiting;
            waiting = null;
            confirm(activity, confirm);
            return;
        }
        SharedPreferences p = preferences(activity);
        if (p.getBoolean(AUTO, true) && UpdateMath.due(System.currentTimeMillis(), p.getLong(NEXT, 0))) check(activity, false);
    }

    static void paused(Activity activity) {
        if (front.get() == activity) front = new WeakReference<>(null);
    }

    /** manual = „Nach Updates suchen“: meldet auch, wenn alles aktuell ist oder keine Verbindung besteht. */
    static void check(Activity activity, boolean manual) {
        if (busy) {
            if (manual) toast(activity, "Die Update-Suche läuft schon …");
            return;
        }
        busy = true;
        if (manual) toast(activity, "Suche nach Updates …");
        SharedPreferences p = preferences(activity);
        // Schon vorher eintragen, damit ein Abbruch nicht zu Dauerabfragen führt
        p.edit().putLong(NEXT, System.currentTimeMillis() + UpdateMath.RETRY_MS).apply();
        WORKER.execute(() -> {
            String tag = null;
            String reason = null;
            try {
                tag = latestFromApi();
            } catch (IOException | JSONException | RuntimeException e) {
                reason = why(e);
            }
            if (tag == null) {
                try {
                    tag = latestFromPage();
                } catch (IOException | RuntimeException e) {
                    reason = (reason == null ? "" : reason + " / ") + why(e);
                }
            }
            String found = tag;
            String failed = reason;
            MAIN.post(() -> {
                busy = false;
                long now = System.currentTimeMillis();
                if (found != null) p.edit().putLong(NEXT, now + UpdateMath.INTERVAL_MS).apply();
                if (front.get() != activity || activity.isFinishing() || activity.isDestroyed()) {
                    // Inzwischen woanders: beim nächsten Öffnen noch einmal
                    if (found != null && UpdateMath.versionCode(found) > installed(activity)) p.edit().putLong(NEXT, 0).apply();
                    return;
                }
                if (found == null) {
                    if (manual) toast(activity, "Keine Verbindung zu GitHub. Bitte später noch einmal versuchen. (" + failed + ")");
                } else if (UpdateMath.offer(UpdateMath.versionCode(found), installed(activity), manual,
                        p.getLong(LATER_VERSION, 0), p.getLong(LATER_AT, 0), now)) {
                    offer(activity, found);
                } else if (manual) {
                    toast(activity, "Du hast schon die neueste Version (" + installedName(activity) + ").");
                }
            });
        });
    }

    private static void offer(Activity activity, String tag) {
        new AlertDialog.Builder(activity)
                .setTitle("Update verfügbar")
                .setMessage("Kipp-Start " + UpdateMath.name(tag) + " ist da (du hast " + installedName(activity) + ").\n\n"
                        + "Dein Foto, dein Startbildschirm und deine Einstellungen bleiben erhalten.")
                .setPositiveButton("Jetzt installieren", (d, w) -> install(activity, tag))
                .setNegativeButton("Später", (d, w) -> preferences(activity).edit()
                        .putLong(LATER_VERSION, UpdateMath.versionCode(tag))
                        .putLong(LATER_AT, System.currentTimeMillis()).apply())
                .show();
    }

    private static void install(Activity activity, String tag) {
        // Einmalig nötig: Android muss der App erlauben, Updates zu installieren
        if (!activity.getPackageManager().canRequestPackageInstalls()) {
            new AlertDialog.Builder(activity)
                    .setTitle("Einmalige Erlaubnis nötig")
                    .setMessage("Schalte im nächsten Fenster „Aus dieser Quelle zulassen“ ein und geh dann zurück. Kipp-Start bietet das Update danach noch einmal an.")
                    .setPositiveButton("Weiter", (d, w) -> {
                        preferences(activity).edit().putLong(NEXT, 0).remove(LATER_VERSION).apply();
                        try {
                            activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:" + activity.getPackageName())));
                        } catch (RuntimeException e) {
                            toast(activity, "Android konnte die Einstellung nicht öffnen.");
                        }
                    })
                    .setNegativeButton("Abbrechen", null)
                    .show();
            return;
        }
        if (busy) return;
        busy = true;
        toast(activity, "Update wird geladen …");
        Context app = activity.getApplicationContext();
        WORKER.execute(() -> {
            String error = null;
            try {
                downloadAndInstall(app, DOWNLOAD + tag + "/" + APK_NAME);
            } catch (IOException | RuntimeException e) {
                error = why(e);
            }
            String failed = error;
            MAIN.post(() -> {
                busy = false;
                if (failed != null) toast(app, "Update fehlgeschlagen: " + failed);
            });
        });
    }

    /** Lädt die APK direkt in eine Installations-Sitzung; danach zeigt Android seine Nachfrage. */
    private static void downloadAndInstall(Context context, String url) throws IOException {
        PackageInstaller installer = context.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(context.getPackageName());
        int id = installer.createSession(params);
        try (PackageInstaller.Session session = installer.openSession(id)) {
            HttpURLConnection connection = open(url, true);
            try {
                requireOk(connection);
                try (InputStream in = connection.getInputStream();
                     OutputStream out = session.openWrite(APK_NAME, 0, connection.getContentLengthLong())) {
                    byte[] buffer = new byte[65536];
                    for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                    session.fsync(out);
                }
            } finally {
                connection.disconnect();
            }
            // Veränderbar, weil Android das Ergebnis einträgt; das Ziel ist fest
            PendingIntent status = PendingIntent.getBroadcast(context, 41,
                    new Intent(context, UpdateReceiver.class).setAction(ACTION_STATUS),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE);
            session.commit(status.getIntentSender());
        } catch (IOException | RuntimeException e) {
            try {
                installer.abandonSession(id);
            } catch (RuntimeException ignored) {
                // Sitzung ist schon zu
            }
            throw e;
        }
    }

    /** Android will die Installation bestätigt haben. Aus dem Hintergrund darf kein Fenster aufgehen, dann wartet sie. */
    static void needsConfirmation(Intent confirm) {
        Activity activity = front.get();
        if (activity == null) waiting = confirm;
        else confirm(activity, confirm);
    }

    private static void confirm(Activity activity, Intent confirm) {
        try {
            activity.startActivity(confirm);
        } catch (RuntimeException e) {
            toast(activity, "Die Installation konnte nicht gestartet werden.");
        }
    }

    private static String latestFromApi() throws IOException, JSONException {
        HttpURLConnection connection = open(API, true);
        try {
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            requireOk(connection);
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                return valid(new JSONObject(out.toString("UTF-8")).optString("tag_name", ""));
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String latestFromPage() throws IOException {
        HttpURLConnection connection = open(PAGE, false);
        try {
            int code = connection.getResponseCode();
            if (code < 300 || code >= 400) throw new IOException("HTTP " + code);
            return valid(UpdateMath.tagFrom(connection.getHeaderField("Location")));
        } finally {
            connection.disconnect();
        }
    }

    private static String valid(String tag) throws IOException {
        if (UpdateMath.versionCode(tag) < 0) throw new IOException("unbekannte Version");
        return tag;
    }

    private static HttpURLConnection open(String url, boolean follow) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(15_000);
        connection.setReadTimeout(30_000);
        connection.setInstanceFollowRedirects(follow);
        connection.setRequestProperty("User-Agent", "Kipp-Start-Android");
        return connection;
    }

    private static void requireOk(HttpURLConnection connection) throws IOException {
        int code = connection.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + code);
    }

    private static long installed(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).getLongVersionCode();
        } catch (PackageManager.NameNotFoundException e) {
            return Long.MAX_VALUE; // kann nicht vorkommen; dann lieber nichts anbieten
        }
    }

    static String installedName(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "?";
        }
    }

    private static String why(Exception e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    static void toast(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_LONG).show();
    }
}
