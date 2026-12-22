package de.auria.kipphintergrund;

/** Prüfungen für UpdateMath (neu in 0.48): Versionsnamen, Abstände und wann ein Update angeboten wird. */
public final class UpdateCheck {
    private static int passed;

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }

    public static void main(String[] args) {
        require(UpdateMath.versionCode("v0.47.36") == 1036, "Bau 36 = versionCode 1036");
        require(UpdateMath.versionCode("v1.0.120") == 1120, "Bau 120");
        for (String bad : new String[] {null, "", "latest", "v0.47", "0.47.36", "v0.47.36/../x", "v0.47.x", "v0.47.36-test", "v0.47.36\n"}) {
            require(UpdateMath.versionCode(bad) == -1, "Ungültiger Name: " + bad);
        }
        require(UpdateMath.name("v0.47.36").equals("0.47"), "Anzeige");
        require("v0.47.36".equals(UpdateMath.tagFrom("https://github.com/Scarhand1988/kipp-start/releases/tag/v0.47.36")), "Weiterleitung");
        require(UpdateMath.versionCode(UpdateMath.tagFrom("https://github.com/Scarhand1988/kipp-start/releases")) == -1, "Kein Release");

        long now = 1_800_000_000_000L;
        require(UpdateMath.due(now, 0), "Erste Suche sofort");
        require(!UpdateMath.due(now, now + 1000), "Noch nicht fällig");
        require(UpdateMath.due(now, now), "Fällig");
        require(UpdateMath.due(now, now + 90L * 24 * 3600_000), "Uhr war verstellt: trotzdem suchen");

        require(UpdateMath.offer(1037, 1036, false, 0, 0, now), "Neuere Version anbieten");
        require(!UpdateMath.offer(1036, 1036, true, 0, 0, now), "Gleiche Version nie");
        require(!UpdateMath.offer(1035, 1036, true, 0, 0, now), "Ältere Version nie");
        require(!UpdateMath.offer(1037, 1036, false, 1037, now - 1000, now), "Später: Ruhe");
        require(UpdateMath.offer(1037, 1036, true, 1037, now - 1000, now), "Von Hand trotzdem");
        require(UpdateMath.offer(1038, 1036, false, 1037, now - 1000, now), "Noch neuere Version trotzdem");
        require(UpdateMath.offer(1037, 1036, false, 1037, now - UpdateMath.LATER_MS, now), "Nach drei Tagen wieder");
        System.out.println("UpdateCheck: " + passed + " Prüfungen bestanden");
    }
}
