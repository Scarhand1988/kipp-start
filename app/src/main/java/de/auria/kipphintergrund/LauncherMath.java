package de.auria.kipphintergrund;

/**
 * Rechenhilfen für den eigenen Startbildschirm „Kipp-Start“ (neu in 0.12).
 * Reines Java ohne Android-Abhängigkeit, damit es in checks/LauncherCheck geprüft werden kann.
 */
final class LauncherMath {
    /** 0.50: Aufbau wie der Pixel-Launcher, an Bildschirmfotos vom Pixel 10 gemessen (bis 0.49: 4 Spalten, 4 Dock-Plätze). */
    static final int COLUMNS = 5;
    static final int ROWS = 6;
    static final int DOCK = 5;
    /** Runde Symbole, 137 Pixel bei Dichte 2,625. */
    static final int ICON_DP = 52;
    static final float LABEL_SP = 13f;
    static final float LABEL_GAP_DP = 8f;
    /** So viel schmaler als die Zelle ist die Beschriftung insgesamt. */
    static final float LABEL_INSET_DP = 15f;
    /** Rand der Seiten links und rechts; das Dock nimmt denselben, damit die Spalten übereinander stehen. */
    static final float PAGE_SIDE_DP = 11.4f;
    static final float PAGE_TOP_DP = 5.5f;
    /** Von unten nach oben: Abstand, Suchleiste, Abstand, Dock, Seitenpunkte, Abstand. */
    static final float SEARCH_BOTTOM_DP = 6.9f;
    static final float SEARCH_DP = 52.6f;
    static final float SEARCH_SIDE_DP = 24f;
    static final float SEARCH_TOP_DP = 8f;
    static final float DOCK_DP = 64.4f;
    static final float DOTS_DP = 24f;
    static final float DOTS_TOP_DP = 5.9f;
    /** Widgets lassen rundum Luft in ihren Zellen. */
    static final float WIDGET_INSET_X_DP = 7.4f;
    static final float WIDGET_INSET_Y_DP = 5.5f;
    /** Zeilenhöhe der App-Übersicht. */
    static final float DRAWER_ROW_DP = 107f;
    static final float GLANCE_SP = 18f;
    /** Unschärfe von Symbolen, Widgets und Dock bei voller Kipp-Unschärfe (dp). */
    static final float TILT_BLUR_DP = 18f;
    /** Entsperren wie im Video: Symbole starten 35 % größer, unscharf und unsichtbar. */
    static final float UNLOCK_SCALE = .35f;
    static final float UNLOCK_BLUR_DP = 28f;
    /** Seitenwechsel wie im Video: hereinkommende Seite ist durchscheinend und unscharf. */
    static final float PAGE_BLUR_DP = 16f;
    static final float PAGE_SCALE = .06f;
    /** Größte Unschärfe, die als Effekt zwischengespeichert wird (Pixel). */
    static final int MAX_BLUR_PX = 160;
    /**
     * Absatz beim Blättern (neu in 0.13), im Video gemessen: Die Seite bleibt stehen, bis der Finger
     * 15–18 % der Bildschirmbreite zurückgelegt hat, dann blättert sie von selbst.
     */
    static final float DETENT = .16f;
    /** Federkonstante des Einrastens (1/s), kritisch gedämpft; im Video ca. 0,5 s bis zum Stillstand. */
    static final float SPRING_OMEGA = 12.5f;

    private LauncherMath() {}

    static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    /** Deckkraft einer Seite; offset = Abstand von der Bildschirmmitte in Seitenbreiten. */
    static float pageAlpha(float offset) {
        float d = Math.min(1f, Math.abs(offset));
        return clamp01(1f - d * 1.3f);
    }

    /** Unschärfe einer Seite 0 … 1: schnell unscharf, sobald sie die Mitte verlässt. */
    static float pageBlur(float offset) {
        float d = Math.min(1f, Math.abs(offset));
        return 1f - (1f - d) * (1f - d);
    }

    static float pageScale(float offset) {
        return 1f + PAGE_SCALE * Math.min(1f, Math.abs(offset));
    }

    /** Entsperren: 1 = Anfang (groß), 0 = Ruhelage. */
    static float unlockScale(float amount) {
        return 1f + UNLOCK_SCALE * clamp01(amount);
    }

    static float unlockAlpha(float amount) {
        return clamp01(1f - clamp01(amount) * 1.15f);
    }

    /** Unschärfe in ganzen Pixeln aus Kipp-Unschärfe (0 … 1) und Entsperr-Anteil (0 … 1). */
    static int blurPixels(float tiltSoft, float unlock, float density) {
        float px = (clamp01(tiltSoft) * TILT_BLUR_DP + clamp01(unlock) * UNLOCK_BLUR_DP) * density;
        return Math.max(0, Math.min(MAX_BLUR_PX, Math.round(px)));
    }

    /** Zelle zu einer Position, begrenzt auf 0 … count-1. */
    static int cell(float position, float start, float size, int count) {
        if (!(size > 0)) return 0;
        int c = (int) Math.floor((position - start) / size);
        return Math.max(0, Math.min(count - 1, c));
    }

    /** Zellen für ein Widget: Vorgabe des Widgets, sonst aus der Mindestgröße. */
    static int span(int target, float minPixels, float cellPixels, int max) {
        int s = target > 0 ? target : (int) Math.ceil(minPixels / Math.max(1f, cellPixels) - .1f);
        return Math.max(1, Math.min(max, s));
    }

    static boolean fits(boolean[][] used, int x, int y, int w, int h) {
        if (x < 0 || y < 0 || w < 1 || h < 1 || x + w > used.length || y + h > used[0].length) return false;
        for (int i = x; i < x + w; i++) {
            for (int j = y; j < y + h; j++) {
                if (used[i][j]) return false;
            }
        }
        return true;
    }

    /** Nächster freier Platz für w × h möglichst nah an (px, py); null = kein Platz. */
    static int[] nearestFree(boolean[][] used, int w, int h, int px, int py) {
        int[] best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int y = 0; y < used[0].length; y++) {
            for (int x = 0; x < used.length; x++) {
                if (!fits(used, x, y, w, h)) continue;
                int d = (x - px) * (x - px) + (y - py) * (y - py);
                if (d < bestDistance) {
                    bestDistance = d;
                    best = new int[] {x, y};
                }
            }
        }
        return best;
    }

    /** Erster freier Platz in Lesereihenfolge ab Zeile fromRow; null = kein Platz. */
    static int[] firstFree(boolean[][] used, int w, int h, int fromRow) {
        for (int y = Math.max(0, fromRow); y < used[0].length; y++) {
            for (int x = 0; x < used.length; x++) {
                if (fits(used, x, y, w, h)) return new int[] {x, y};
            }
        }
        return null;
    }

    /** Zeilen für count Einträge. */
    static int rows(int count, int columns) {
        return (Math.max(0, count) + columns - 1) / columns;
    }

    /** Höhe von Suchleiste, Dock und Seitenpunkten über der Navigationsleiste. */
    static float bottomDp() {
        return SEARCH_BOTTOM_DP + SEARCH_DP + SEARCH_TOP_DP + DOCK_DP + DOTS_DP;
    }

    /** Dock-Platz zu einer Position; side = Rand links und rechts. */
    static int dockSlot(float x, float width, float side) {
        return cell(x, side, (width - 2 * side) / DOCK, DOCK);
    }

    /** 0.50: Wert einer App für „oft gestartet“: jeder Start zählt 1 und verliert je Woche die Hälfte. */
    static float launchScore(float score, long ageMillis) {
        if (!(score > 0f)) return 0f;
        return (float) (score * Math.pow(.5, Math.max(0L, ageMillis) / (7.0 * 24 * 3600_000)));
    }

    /** Zwei Finger zusammengezogen (wie im Video zum Öffnen der Einstellungen). */
    static boolean pinchedIn(float startSpan, float span) {
        return startSpan > 0 && span < startSpan * .78f;
    }

    /** Wischen nach oben öffnet die App-Übersicht: weit genug oder mit Schwung. */
    static boolean opensDrawer(float dy, float velocityY, float threshold) {
        return dy < -threshold || (velocityY < -1200f && dy < -threshold / 3f);
    }

    /** Zielseite nach dem Loslassen: Schwung blättert eine Seite weiter, sonst die nähere Seite. */
    static int snapPage(float scrollX, float width, float velocityX, float flingVelocity, int pages, int startPage) {
        int last = Math.max(0, pages - 1);
        int page;
        if (Math.abs(velocityX) > flingVelocity) {
            page = velocityX < 0 ? startPage + 1 : startPage - 1;
        } else {
            page = width > 0 ? Math.round(scrollX / width) : startPage;
        }
        page = Math.max(startPage - 1, Math.min(startPage + 1, page));
        return Math.max(0, Math.min(last, page));
    }

    /** Absatz: Seitenschritt nach diesem Fingerweg (+1 = nächste Seite, -1 = vorige, 0 = noch nicht ausgerastet). */
    static int detentStep(float dx, float width) {
        if (!(width > 0) || Math.abs(dx) < DETENT * width) return 0;
        return dx < 0 ? 1 : -1;
    }

    /**
     * Fortschritt 0 → 1 einer kritisch gedämpften Feder nach seconds Sekunden.
     * v0 = Anfangsgeschwindigkeit in Strecken pro Sekunde (Fingertempo beim Ausrasten), begrenzt auf
     * 0 … SPRING_OMEGA, damit die Seite nie über das Ziel hinausschießt.
     */
    static float springProgress(float seconds, float v0) {
        if (!(seconds > 0)) return 0f;
        float w = SPRING_OMEGA;
        float v = Math.max(0f, Math.min(w, v0));
        double e = Math.exp(-w * seconds);
        return (float) Math.min(1.0, 1.0 - (1.0 + (w - v) * seconds) * e);
    }

    static boolean springDone(float seconds, float v0) {
        return seconds > .05f && 1f - springProgress(seconds, v0) < .002f;
    }

    /**
     * Neu in 0.15 – gegen Ruckeln: Kipp-Unschärfe und Abdunklung der Symbole erst bei einer sichtbaren
     * Änderung neu setzen. Jede neue Stufe zwingt die Grafik, den ganzen Bildschirm neu weichzuzeichnen;
     * das Zittern der Hand änderte die Stufe vorher in fast jedem Bild.
     */
    static final int BLUR_STEP = 2;   // Pixel
    static final int DIM_STEP = 3;    // von 255 (ca. 1 % Helligkeit)
    /** Antippen geht durch, sobald die einrastende Seite höchstens so viel ihrer Breite vom Ziel entfernt ist. */
    static final float TAP_SETTLED = .06f;

    /** Neuer Wert erst ab step Abstand zum gesetzten; zurück auf 0 immer sofort. */
    static int settle(int applied, int target, int step) {
        if (target <= 0) return 0;
        return Math.abs(target - applied) >= step ? target : applied;
    }

    /** Unschärfe einer Seite beim Blättern in geraden Pixeln (halb so viele verschiedene Effekte). */
    static int pageBlurPixels(float offset, float density) {
        return 2 * Math.round(pageBlur(offset) * PAGE_BLUR_DP * density / 2f);
    }

    /** Seite liegt (teilweise) im Bild; weiter außen ist sie ohnehin unsichtbar (pageAlpha = 0). */
    static boolean pageVisible(float offset) {
        return Math.abs(offset) < 1f;
    }

    /** Einrastende Seite steht praktisch: Antippen soll das Symbol treffen statt die Seite anzuhalten. */
    static boolean tapThrough(float remainingPixels, float width) {
        return width > 0 && Math.abs(remainingPixels) <= TAP_SETTLED * width;
    }

    /** 0.23: Bild hat seinen Termin verpasst (ruckelig). Ohne Termin (0) zählt ein Bild über 1/60 s. */
    static boolean janky(long totalNanos, long deadlineNanos) {
        long limit = deadlineNanos > 0 ? deadlineNanos : 16_666_667L;
        return totalNanos > limit;
    }

    /** Hintergrund-Versatz 0 … 1 für die Seitenposition (Android-Standard für Startbildschirme). */
    static float wallpaperOffset(float scrollX, float width, int pages) {
        if (pages <= 1 || width <= 0) return .5f;
        return clamp01(scrollX / (width * (pages - 1)));
    }

    // ---------- 0.27: Ordner und Widget-Größe ----------

    /** Spalten im geöffneten Ordner: bis 4 Apps 2, bis 9 Apps 3, sonst 4. */
    static int folderColumns(int count) {
        return count <= 4 ? 2 : count <= 9 ? 3 : 4;
    }

    /** Vorschau im Ordner-Symbol: höchstens 4 Mini-Symbole im 2×2-Raster. */
    static int folderPreviewCount(int count) {
        return Math.max(0, Math.min(4, count));
    }

    /** Durchmesser eines Mini-Symbols im Ordner, Anteil der Symbolgröße. */
    static final float FOLDER_MINI = .42f;

    /** 0.50: Mitte des i-ten Mini-Symbols gegenüber der Ordner-Mitte (Anteile): 2 nebeneinander, 3 im Dreieck, 4 im Quadrat. */
    static void folderSpot(int i, int count, float[] out) {
        float d = .235f;
        if (count <= 1) {
            out[0] = out[1] = 0f;
        } else if (count == 2) {
            out[0] = i == 0 ? -d : d;
            out[1] = 0f;
        } else if (count == 3) {
            out[0] = i == 0 ? 0f : i == 1 ? -d : d;
            out[1] = i == 0 ? -.25f : .16f;
        } else {
            out[0] = i % 2 == 0 ? -d : d;
            out[1] = i < 2 ? -d : d;
        }
    }

    /** Karte über dem Symbol: Mitte beim Symbol, aber ganz im erlaubten Bereich. Ergebnis: Anfang der Karte. */
    static int cardStart(float center, int size, int min, int max) {
        return Math.round(Math.max(min, Math.min(Math.max(min, max - size), center - size / 2f)));
    }

    /** Größte Spanne aus einer Pixel-Obergrenze (0 = keine Grenze). */
    static int maxSpan(float maxPixels, float cellPixels, int max) {
        if (maxPixels <= 0) return max;
        int s = (int) Math.floor(maxPixels / Math.max(1f, cellPixels) + .1f);
        return Math.max(1, Math.min(max, s));
    }

    /**
     * Widget um einen Schritt größer oder kleiner machen (dw, dh je -1, 0 oder 1). Wächst nach rechts und unten.
     * Liefert {w, h} oder null, wenn der Schritt nicht geht (Grenze, Rand oder belegter Platz).
     * {@code used} darf das Widget selbst nicht enthalten.
     */
    static int[] resize(boolean[][] used, int x, int y, int w, int h, int dw, int dh,
            int minW, int minH, int maxW, int maxH) {
        int nw = w + dw;
        int nh = h + dh;
        if (nw == w && nh == h) return null;
        if (nw < Math.max(1, minW) || nh < Math.max(1, minH)) return null;
        if (nw > maxW || nh > maxH) return null;
        if (x + nw > COLUMNS || y + nh > ROWS) return null;
        if (!fits(used, x, y, nw, nh)) return null;
        return new int[] {nw, nh};
    }

    // ---------- 0.28: Sicherung ----------

    /** Sicherung lesbar: richtiges Format und keine neuere Fassung, als diese App kennt. */
    static boolean backupReadable(String format, int version, String expectedFormat, int maxVersion) {
        return format != null && format.equals(expectedFormat) && version >= 1 && version <= maxVersion;
    }

    /** Platz für ein wiederhergestelltes Widget: gespeicherter Platz, wenn frei, sonst der erste freie. {x, y} oder null. */
    static int[] restoreSpot(boolean[][] used, int x, int y, int w, int h) {
        if (fits(used, x, y, w, h)) return new int[] {x, y};
        return firstFree(used, w, h, 0);
    }

    // ---------- 0.30: Tiefen-Effekt (Fokus folgt der Neigung) ----------

    /** Ab dieser Neigung zeigt der Fokus die volle Richtung; darunter blendet er weich ein (kein Zittern bei Ruhe). */
    static final float DEPTH_FULL_DIR = .15f;
    /** Wie stark die scharfen Symbole größer werden (0.31: 16 % statt 7 %). */
    static final float DEPTH_SCALE = .16f;
    /** 0.31: Die unscharfe Seite tritt zurück (bis 6 % kleiner). */
    static final float DEPTH_SINK = .06f;
    /** 0.31: Angehobene Symbole wandern in Kipprichtung mit (in dp). */
    static final float DEPTH_SHIFT_DP = 7f;

    /**
     * Unschärfe-Anteil eines Symbols 0 (ganz scharf, „angehoben“) … 1 (volle Unschärfe wie bisher).
     * u, v = Lage der Symbol-Mitte auf dem Bildschirm (-1 links/oben … 1 rechts/unten),
     * dirX, dirY = Neigung (-1 … 1). Die Seite in Neigungsrichtung wird scharf, die andere bleibt unscharf.
     */
    static float depthAmount(float u, float v, float dirX, float dirY) {
        float m = (float) Math.hypot(dirX, dirY);
        if (m < 1e-4f) return 1f;
        float p = (u * dirX + v * dirY) / m;          // -1.4 … 1.4: wie weit das Symbol auf der scharfen Seite liegt
        float mm = Math.min(1f, m);
        float a = clamp01((focusCenter(mm) - p) * focusSlope(mm));
        return 1f + (Math.max(a, focusFloor(mm)) - 1f) * Math.min(1f, m / DEPTH_FULL_DIR);
    }

    // Gemeinsamer Verlauf für Symbole, Hintergrund, Einstellungen und Pixel-Overlay.
    // Anfangs bleibt die Mitte gut lesbar, am Ende nur die äußere Spalte.
    static float focusCenter(float m) {
        return .34f + .56f * smooth(m);
    }

    static float focusSlope(float m) {
        return .72f + .78f * smooth(m);
    }

    static float focusFloor(float m) {
        return DEPTH_FLOOR * smooth(clamp01((m - .76f) / .24f));
    }

    private static float smooth(float t) {
        return t * t * (3f - 2f * t);
    }

    /** 0.32: Rest-Unschärfe der scharfen Seite bei voller Neigung. */
    static final float DEPTH_FLOOR = .22f;
    /** 0.32: Unscharfe Symbole verblassen (bis 82 % durchsichtig), wie im Video. */
    static final float DEPTH_FADE = .82f;

    /** 0.32: Deckkraft eines Symbols: scharfe Seite voll, unscharfe Seite verblasst mit der Neigung. */
    static float depthAlpha(float amount, float soft) {
        float a = Math.max(0f, Math.min(1f, amount));
        float s = Math.max(0f, Math.min(1f, soft));
        return 1f - DEPTH_FADE * a * a * s;
    }

    /** 0.34: So viel der Abdunklung trifft bei voller Neigung auch die scharfe Seite (im Standbild 200 → 90). */
    static final float DEPTH_SHADE = .7f;

    /**
     * 0.34: Anteil der Abdunklung für ein Symbol. Unscharfe Seite wie bisher voll; die scharfe Seite bleibt
     * bis zu mittlerer Neigung hell und wird erst bei starker Neigung (ab 0,6) deutlich dunkler.
     */
    static float depthShade(float amount, float tilt) {
        float a = Math.max(0f, Math.min(1f, amount));
        float t = Math.max(0f, Math.min(1f, (Math.abs(tilt) - .6f) / .4f));
        return Math.max(a, DEPTH_SHADE * smooth(t));
    }

    /** Anheben 0 … 1: nur während gekippt wird (soft) und nur für die scharfe Seite. */
    static float depthLift(float amount, float soft) {
        return Math.max(0f, Math.min(1f, (1f - amount) * soft));
    }

    static float depthScale(float lift) {
        return 1f + DEPTH_SCALE * lift;
    }

    /** 0.31: Größe mit Zurücktreten der unscharfen Seite: vorn größer, hinten kleiner, ohne Kippen 1. */
    static float depthScale(float amount, float soft) {
        float s = Math.max(0f, Math.min(1f, soft));
        float a = Math.max(0f, Math.min(1f, amount));
        return 1f + DEPTH_SCALE * (1f - a) * s - DEPTH_SINK * a * s;
    }

    /** 0.31: Verschiebung eines angehobenen Symbols in Kipprichtung (Pixel) – wirkt wie näher am Auge. */
    static float depthShift(float lift, float dir, float density) {
        return Math.max(-1f, Math.min(1f, dir)) * lift * DEPTH_SHIFT_DP * density;
    }

    /** Lage einer Mitte im Bereich 0 … size als -1 … 1. */
    static float depthCoord(float center, float size) {
        if (size <= 0) return 0f;
        return Math.max(-1f, Math.min(1f, center / size * 2f - 1f));
    }

    // ---------- 0.42: Übergangseffekte ----------

    static final int STYLE_BLUR = 0;
    static final int STYLE_DEPTH = 1;
    static final int STYLE_CUBE = 2;
    static final String[] STYLE_NAMES = {"Unschärfe", "Tiefe", "Würfel"};
    /** Tiefe: die weggehende Seite tritt bis auf 85 % zurück und verblasst. */
    static final float DEPTH_PAGE_SCALE = .15f;
    /** Rückkehr aus einer App: Startbildschirm setzt sich von 106 % in 0,32 s auf seinen Platz. */
    static final float RETURN_SCALE = 1.06f;
    static final long RETURN_MS = 320;

    static int pageStyle(int value) {
        return value < STYLE_BLUR || value > STYLE_CUBE ? STYLE_BLUR : value;
    }

    /**
     * Seite beim Blättern je Stil: {@code out} = {Deckkraft, Maßstab, Drehung um die senkrechte Achse (Grad),
     * Drehpunkt x als Anteil der Breite, Unschärfe 0 … 1, Verschiebung x als Anteil der Breite, Ebene (-1 = dahinter)}.
     * {@code offset}: 0 = Mitte, ±1 = eine Seite daneben.
     */
    static void pageLook(int style, float offset, float[] out) {
        float o = Math.max(-1f, Math.min(1f, offset));
        float a = Math.abs(o);
        out[5] = 0f;
        out[6] = 0f;
        switch (pageStyle(style)) {
            case STYLE_DEPTH:
                // 0.43: Seiten liegen hintereinander – die linke gleitet normal, die rechte bleibt dahinter liegen
                // und tritt aus der Tiefe (85 %) nach vorn
                out[2] = 0f;
                out[3] = .5f;
                out[4] = 0f;
                if (o <= 0f) {
                    out[0] = 1f;
                    out[1] = 1f;
                } else {
                    out[0] = 1f - o;
                    out[1] = 1f - DEPTH_PAGE_SCALE * o;
                    out[5] = -o;
                    out[6] = -1f;
                }
                break;
            case STYLE_CUBE:
                out[0] = 1f - .35f * a;
                out[1] = 1f;
                out[2] = 90f * o;
                out[3] = o < 0f ? 1f : 0f;
                out[4] = 0f;
                break;
            default:
                out[0] = pageAlpha(o);
                out[1] = pageScale(o);
                out[2] = 0f;
                out[3] = .5f;
                out[4] = pageBlur(o);
                break;
        }
    }

    // ---------- 0.41: Flüssige Ordner und Leuchteffekt ----------

    /** Ordner wächst in 0,42 s aus seinem Symbol und schwingt leicht über (Nachfedern). */
    static final long LIQUID_OPEN_MS = 420;
    static final long LIQUID_CLOSE_MS = 240;
    static final float LIQUID_OVERSHOOT = 1.4f;
    /** Lichtschein: warmes Weiß, bis 55 % deckend, Radius 0,8 × Symbolgröße. */
    static final int GLOW_COLOR = 0xFFFFF1DC;
    static final float GLOW_MAX_ALPHA = .55f;
    static final float GLOW_RADIUS = .8f;
    static final long TAP_GLOW_MS = 450;

    /**
     * Startlage des Ordners: so verschoben und verkleinert, dass er genau auf dem Symbol liegt.
     * {@code out} = {Verschiebung x, Verschiebung y, Maßstab x, Maßstab y}; Drehpunkt ist die Mitte des Ordners.
     */
    static void liquidStart(float iconCx, float iconCy, float iconSize, float cardCx, float cardCy, float cardW, float cardH,
                            float[] out) {
        out[0] = iconCx - cardCx;
        out[1] = iconCy - cardCy;
        out[2] = cardW <= 0 ? 1f : Math.max(.05f, Math.min(1f, iconSize / cardW));
        out[3] = cardH <= 0 ? 1f : Math.max(.05f, Math.min(1f, iconSize / cardH));
    }

    /** Lichtschein auf Zehntel gerundet (0 … 1). */
    static float glowStep(float strength) {
        return Math.round(Math.max(0f, Math.min(1f, strength)) * 10f) / 10f;
    }

    /**
     * Lichtschein beim Kippen: nur hinter der scharfen Seite ({@code amount} 0 = scharf, 1 = unscharf) und erst,
     * wenn das Handy merklich gekippt ist ({@code tilt} 0 … 1).
     */
    static float glowAmount(float amount, float tilt) {
        float sharp = 1f - Math.max(0f, Math.min(1f, amount));
        float t = Math.max(0f, Math.min(1f, (tilt - .1f) / .5f));
        return sharp * sharp * t;
    }

    // ---------- 0.40: Einstellungs-Fenster ----------

    /** Fenster gleitet in 0,3 s von unten hoch (Video), schließt etwas schneller. */
    static final long SHEET_OPEN_MS = 300;
    static final long SHEET_CLOSE_MS = 220;
    /** Unschärfe des Startbildschirms hinter dem offenen Fenster (dp). */
    static final float SHEET_BLUR_DP = 22f;

    /** Öffnungsgrad 0 … 1 → Stufe 0 … 100 für den Hintergrund (begrenzt). */
    static int sheetLevel(float progress) {
        return Math.round(Math.max(0f, Math.min(1f, progress)) * 100f);
    }

    /** Öffnungsgrad 0 … 1 → Unschärfe des Startbildschirms in Pixeln. */
    static int sheetBlurPixels(float progress, float density) {
        return Math.min(MAX_BLUR_PX, Math.round(Math.max(0f, Math.min(1f, progress)) * SHEET_BLUR_DP * density));
    }

    // ---------- 0.38: eigenes Uhr-Widget wie im Video ----------

    /** Größe beim Hinzufügen: 2 × 2 Zellen, wie Uhr und Wetter nebeneinander im Video. */
    static final int CLOCK_W = 2;
    static final int CLOCK_H = 2;
    /** Strichkranz: ein Strich pro Minute, jeder fünfte etwas länger. */
    static final int CLOCK_TICKS = 60;
    /** Eckradius im Verhältnis zur Seitenlänge (Standbilder: etwa ein Fünftel). */
    static final float CLOCK_CORNER = .2f;
    /** Breite der Uhrzeit im Verhältnis zur Seitenlänge. */
    static final float CLOCK_TEXT_WIDTH = .74f;

    /** Größe ändern: mindestens 2 × 2, höchstens die ganze Seitenbreite. */
    static int[] clockSpanLimits() {
        return new int[] {CLOCK_W, CLOCK_H, COLUMNS, Math.min(ROWS, COLUMNS)};
    }

    /** Uhrzeit wie im Video: Stunde ohne führende Null, Minuten zweistellig („9:05“, „16:17“). */
    static String clockText(int hour24, int minute, boolean is24) {
        int h = hour24 % 24;
        if (!is24) {
            h %= 12;
            if (h == 0) h = 12;
        }
        int m = Math.max(0, Math.min(59, minute));
        return h + ":" + (m < 10 ? "0" : "") + m;
    }

    /** Millisekunden bis zur nächsten vollen Minute (mindestens 1 s, damit kein Dauer-Neuzeichnen entsteht). */
    static long clockDelay(long nowMillis) {
        long rest = 60_000L - Math.floorMod(nowMillis, 60_000L);
        return Math.max(1_000L, rest + 50L);
    }

    /**
     * Punkt {@code i} von {@code n} auf dem Rand eines abgerundeten Quadrats (Seite {@code s}, Eckradius {@code r}),
     * gleichmäßig verteilt, im Uhrzeigersinn ab oben Mitte. {@code out} = {x, y, nx, ny} mit Normale nach außen.
     */
    static void clockTick(int i, int n, float s, float r, float[] out) {
        r = Math.max(0f, Math.min(r, s / 2f));
        float straight = s - 2f * r;
        float arc = (float) (Math.PI / 2.0) * r;
        float perimeter = 4f * straight + 4f * arc;
        float d = perimeter <= 0f ? 0f : perimeter * Math.floorMod(i, Math.max(1, n)) / (float) Math.max(1, n);
        // Strecke 0: obere Kante rechte Hälfte
        if (d <= straight / 2f) { set(out, s / 2f + d, 0f, 0f, -1f); return; }
        d -= straight / 2f;
        float[][] corners = {{s - r, r}, {s - r, s - r}, {r, s - r}, {r, r}};
        double[] start = {-Math.PI / 2.0, 0.0, Math.PI / 2.0, Math.PI};
        for (int k = 0; k < 4; k++) {
            if (d <= arc) {
                double a = start[k] + (r <= 0f ? 0.0 : d / r);
                float nx = (float) Math.cos(a);
                float ny = (float) Math.sin(a);
                set(out, corners[k][0] + r * nx, corners[k][1] + r * ny, nx, ny);
                return;
            }
            d -= arc;
            float len = k == 3 ? straight / 2f : straight;
            if (d <= len) {
                switch (k) {
                    case 0: set(out, s, r + d, 1f, 0f); return;
                    case 1: set(out, s - r - d, s, 0f, 1f); return;
                    case 2: set(out, 0f, s - r - d, -1f, 0f); return;
                    default: set(out, r + d, 0f, 0f, -1f); return;
                }
            }
            d -= len;
        }
        set(out, s / 2f, 0f, 0f, -1f);
    }

    private static void set(float[] out, float x, float y, float nx, float ny) {
        out[0] = x;
        out[1] = y;
        out[2] = nx;
        out[3] = ny;
    }
}
