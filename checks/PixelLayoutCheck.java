package de.auria.kipphintergrund;

/** Prüfungen für den Aufbau nach dem Pixel-Launcher (neu in 0.50), verglichen mit Maßen vom Pixel 10. */
public final class PixelLayoutCheck {
    private static int passed;

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }

    private static void near(float value, float expected, String message) {
        require(Math.abs(value - expected) <= 4f, message + ": " + value + " statt " + expected);
    }

    private static int px(float dp) {
        return Math.round(dp * 2.625f);
    }

    public static void main(String[] args) {
        // Bildschirm 1080 × 2424, oben 173 Pixel Statusleiste, unten 126 Pixel Navigationsleiste
        int width = 1080, height = 2424, top = 173, bottom = 126;
        int side = px(LauncherMath.PAGE_SIDE_DP);
        float cellW = (width - 2 * side) / (float) LauncherMath.COLUMNS;
        float gridTop = top + px(LauncherMath.PAGE_TOP_DP);
        float gridBottom = height - bottom - px(LauncherMath.bottomDp() + LauncherMath.DOTS_TOP_DP);
        float cellH = (gridBottom - gridTop) / LauncherMath.ROWS;
        require(LauncherMath.COLUMNS == 5 && LauncherMath.ROWS == 6 && LauncherMath.DOCK == 5, "5 × 6 und 5 im Dock");
        for (int c = 0; c < 5; c++) near(side + c * cellW + cellW / 2f, 132.5f + 204 * c, "Mitte Spalte " + c);
        for (int r = 0; r < 6; r++) near(gridTop + r * cellH + cellH / 2f, 328f + 281 * r, "Mitte Reihe " + r);
        // Symbol und Name in der Zelle (Schrift 13 sp ohne Vergrößerung)
        float block = px(LauncherMath.ICON_DP) + px(LauncherMath.LABEL_GAP_DP) + px(LauncherMath.LABEL_SP);
        near(gridTop + cellH + (cellH - block) / 2f, 513f, "Oberkante der Symbole in Reihe 1");
        near(px(LauncherMath.ICON_DP), 137f, "Symbolgröße");
        // Uhr-Widget 5 × 2 ab Reihe 1
        near(side + px(LauncherMath.WIDGET_INSET_X_DP), 50f, "Widget links");
        near(gridTop + cellH + px(LauncherMath.WIDGET_INSET_Y_DP), 483f, "Widget oben");
        near(gridTop + 3 * cellH - px(LauncherMath.WIDGET_INSET_Y_DP), 1016f, "Widget unten");
        // Unterer Bereich
        float y = height - bottom - px(LauncherMath.SEARCH_BOTTOM_DP);
        near(y, 2280f, "Suchleiste unten");
        y -= px(LauncherMath.SEARCH_DP);
        near(y, 2142f, "Suchleiste oben");
        near(px(LauncherMath.SEARCH_SIDE_DP), 63f, "Suchleiste links");
        y -= px(LauncherMath.SEARCH_TOP_DP);
        near(y, 2121f, "Dock unten");
        y -= px(LauncherMath.DOCK_DP);
        near(y, 1952f, "Dock oben");
        near(y - px(LauncherMath.DOTS_DP), 1889f, "Seitenpunkte oben");
        near(px(LauncherMath.DRAWER_ROW_DP), 281f, "Zeile der App-Übersicht");
        for (int s = 0; s < 5; s++) require(LauncherMath.dockSlot(132.5f + 204 * s, width, side) == s, "Dock-Platz unter Spalte " + s);

        // Umstieg von 4 Spalten: jeder alte Platz ist im neuen Raster gültig, nichts überlappt neu
        for (int x = 0; x < 4; x++) for (int row = 0; row < 6; row++) for (int w = 1; x + w <= 4; w++) for (int h = 1; row + h <= 6; h++) {
            require(LauncherMath.fits(new boolean[LauncherMath.COLUMNS][LauncherMath.ROWS], x, row, w, h), "Alter Platz passt");
        }
        boolean[][] full = new boolean[LauncherMath.COLUMNS][LauncherMath.ROWS];
        for (int x = 0; x < 4; x++) for (int row = 0; row < 6; row++) full[x][row] = true;
        int[] free = LauncherMath.firstFree(full, 1, 1, 0);
        require(free != null && free[0] == 4 && free[1] == 0, "Volle alte Seite bekommt eine freie fünfte Spalte");
        require(LauncherMath.backupReadable("f", 1, "f", 2) && LauncherMath.backupReadable("f", 2, "f", 2)
                && !LauncherMath.backupReadable("f", 2, "f", 1), "Alte Sicherungen lesbar, neue nicht in alten Versionen");

        // Ordner-Symbol: Mini-Symbole bleiben im Bild und überdecken sich nicht
        float[] a = new float[2], b = new float[2];
        for (int n = 1; n <= 4; n++) for (int i = 0; i < n; i++) {
            LauncherMath.folderSpot(i, n, a);
            float half = LauncherMath.FOLDER_MINI / 2f;
            require(Math.abs(a[0]) + half <= .5f && Math.abs(a[1]) + half <= .5f, "Mini-Symbol im Bild");
            for (int k = 0; k < i; k++) {
                LauncherMath.folderSpot(k, n, b);
                require(Math.hypot(a[0] - b[0], a[1] - b[1]) >= LauncherMath.FOLDER_MINI, "Mini-Symbole getrennt");
            }
        }
        require(LauncherMath.cardStart(540, 456, 42, 1038) == 312, "Ordner-Karte mittig über dem Symbol");
        require(LauncherMath.cardStart(60, 456, 42, 1038) == 42 && LauncherMath.cardStart(1070, 456, 42, 1038) == 582, "Karte bleibt im Bild");
        require(LauncherMath.cardStart(500, 2000, 42, 1038) == 42, "Zu große Karte beginnt am Rand");

        require(LauncherMath.rows(0, 5) == 0 && LauncherMath.rows(5, 5) == 1 && LauncherMath.rows(6, 5) == 2 && LauncherMath.rows(-1, 5) == 0, "Zeilen");
        long week = 7L * 24 * 3600_000;
        require(Math.abs(LauncherMath.launchScore(4f, week) - 2f) < 1e-3 && LauncherMath.launchScore(4f, -5) == 4f
                && LauncherMath.launchScore(0f, 0) == 0f && LauncherMath.launchScore(Float.NaN, 0) == 0f, "Oft gestartet: Halbwert eine Woche");
        System.out.println("PixelLayoutCheck: " + passed + " Prüfungen bestanden");
    }
}
