package de.auria.kipphintergrund;

/** Prüfungen für Activation (neu in 0.47): Reihenfolge und Anzeige hinter „Effekt aktivieren“. */
public final class ActivationCheck {
    private static int passed;

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }

    public static void main(String[] args) {
        require(Activation.next(false, false, false) == Activation.PHOTO, "Zuerst das Foto");
        require(Activation.next(false, true, true) == Activation.PHOTO, "Ohne Foto nie fertig");
        require(Activation.next(true, false, false) == Activation.HOME, "Startbildschirm vor Hintergrund");
        require(Activation.next(true, false, true) == Activation.HOME, "Nur Startbildschirm fehlt");
        require(Activation.next(true, true, false) == Activation.WALLPAPER, "Hintergrund zuletzt");
        require(Activation.next(true, true, true) == Activation.DONE, "Fertig");

        // Jede Reihe aus bestätigten Schritten endet, ohne einen Schritt doppelt zu fragen
        boolean[] have = new boolean[3];
        int asked = 0;
        for (int step; (step = Activation.next(have[0], have[1], have[2])) != Activation.DONE; asked++) {
            require(!have[step], "Schritt doppelt gefragt");
            have[step] = true;
        }
        require(asked == 3, "Genau drei Schritte");

        for (int bits = 0; bits < 16; bits++) {
            boolean p = (bits & 1) != 0, h = (bits & 2) != 0, w = (bits & 4) != 0, s = (bits & 8) != 0;
            require(Activation.active(p, h, w, s) == (bits == 15), "Aktiv nur, wenn alles da ist");
            String text = Activation.status(p, h, w, s);
            require(text.equals("Effekt ist aktiv") == (bits == 15), "Anzeige passt zum Zustand");
            require(!text.endsWith(": ") && !text.endsWith(", "), "Keine leere Aufzählung");
        }
        require(Activation.status(true, false, false, true).equals("Es fehlt noch: Startbildschirm, Hintergrund"), "Aufzählung");

        require(Activation.blocked(1000, 1050), "Sofortige Absage: Android zeigt das Fenster nicht mehr");
        require(!Activation.blocked(1000, 2500), "Von Hand abgelehnt: nicht weiter drängen");
        System.out.println("ActivationCheck: " + passed + " Prüfungen bestanden");
    }
}
