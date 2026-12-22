package de.auria.kipphintergrund;

/**
 * „Bild bleibt auf dem Nullpunkt“ (neu in 0.49). Der ganze Startbildschirm steht wie eine feste Ebene im Raum, das Handy
 * kippt davor weg: An der weggekippten Kante berühren sich Glas und Ebene, zur nahen Seite liegt die Ebene immer
 * weiter hinter dem Glas, wird dort schmaler und verschwindet hinter dem Rand.
 *
 * Am Video nachgemessen (Display entzerrt, Sekunde 3,0 gegen 1,3): ein Drehwinkel von etwa 35° und ein Augenabstand von
 * vier Bildschirmbreiten treffen die Lage der Symbole auf 3 % genau (von Hand markiert). Reines Java, geprüft in checks/PlaneCheck.
 *
 * Winkel in Bogenmaß: angleX > 0 = rechte Kante kommt zum Betrachter, angleY > 0 = untere Kante kommt zum Betrachter.
 */
final class Plane3d {
    /** Abstand des Auges, in kurzen Bildschirmseiten. */
    static final float EYE = 4f;
    /** Weiter dreht die Ebene nicht mit. */
    static final float MAX_ANGLE = (float) Math.toRadians(40);
    /** Darunter gilt das Handy als gerade: keine Verzerrung. */
    static final float FLAT = .0008f;
    /** Breite des weichen Bildrands, Anteil der kurzen Seite. */
    static final float FEATHER = .02f;

    private Plane3d() {}

    static boolean flat(float angleX, float angleY) {
        return Math.abs(angleX) < FLAT && Math.abs(angleY) < FLAT;
    }

    static float limit(float angle) {
        return Math.max(-MAX_ANGLE, Math.min(MAX_ANGLE, angle));
    }

    /** Welcher Punkt der feststehenden Ebene ist am Punkt (x, y) des Displays zu sehen? */
    static void toContent(float x, float y, float width, float height, float angleX, float angleY, float[] out, int at) {
        double ax = limit(angleX), ay = limit(angleY);
        // Drehpunkt: die Kante, die vom Betrachter weg kippt
        double hx = ax > 0 ? 0 : width;
        double hy = ay > 0 ? 0 : height;
        double u = x - hx, v = y - hy;
        double vy = v * Math.cos(ay), vz = v * Math.sin(ay);
        double px = hx + u * Math.cos(ax) - vz * Math.sin(ax);
        double py = hy + vy;
        double pz = u * Math.sin(ax) + vz * Math.cos(ax); // zum Betrachter hin, nie negativ
        double eye = EYE * Math.min(width, height);
        double k = eye / (eye - pz);
        double cx = width / 2.0, cy = height / 2.0;
        out[at] = (float) (cx + (px - cx) * k);
        out[at + 1] = (float) (cy + (py - cy) * k);
    }

    /** Ecken für Matrix.setPolyToPoly: glass = Display-Ecken, content = was dort von der Ebene zu sehen ist. */
    static void corners(float width, float height, float angleX, float angleY, float[] content, float[] glass) {
        for (int i = 0; i < 4; i++) {
            glass[2 * i] = i == 1 || i == 2 ? width : 0;
            glass[2 * i + 1] = i >= 2 ? height : 0;
            toContent(glass[2 * i], glass[2 * i + 1], width, height, angleX, angleY, content, 2 * i);
        }
    }

    /** Weicher Bildrand in Pixeln; wächst mit der Neigung, gerade gehalten 0. */
    static float feather(float angleX, float angleY, float shortSide) {
        float angle = Math.min(1f, (Math.abs(angleX) + Math.abs(angleY)) / .17f);
        return FEATHER * shortSide * angle;
    }
}
