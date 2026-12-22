package de.auria.kipphintergrund;

/** Prüfungen für Plane3d (neu in 0.49): Bild bleibt auf dem Nullpunkt, verglichen mit dem nachgemessenen Video. */
public final class PlaneCheck {
    private static int passed;

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
    }

    private static final float W = 1080, H = 2400;

    private static float[] at(float x, float y, float ax, float ay) {
        float[] out = new float[2];
        Plane3d.toContent(x * W, y * H, W, H, ax, ay, out, 0);
        out[0] /= W;
        out[1] /= H;
        return out;
    }

    public static void main(String[] args) {
        // Gerade: nichts verschoben
        for (float x = 0; x <= 1; x += .25f) for (float y = 0; y <= 1; y += .25f) {
            float[] p = at(x, y, 0, 0);
            require(Math.abs(p[0] - x) < 1e-5 && Math.abs(p[1] - y) < 1e-5, "Gerade: Bild liegt genau auf dem Display");
        }
        // Video, Sekunde 3,0: linke Kante nah, etwa 35°. {Display x, y, gerade x, y}
        float a = (float) -Math.toRadians(35);
        float[][] video = {{.790f, .385f, .825f, .381f}, {.789f, .492f, .825f, .497f}, {.509f, .494f, .600f, .496f},
                {.244f, .393f, .381f, .381f}, {.240f, .876f, .372f, .922f}, {.510f, .895f, .592f, .923f}, {.791f, .910f, .812f, .923f}};
        for (float[] m : video) {
            float[] p = at(m[0], m[1], a, 0);
            require(Math.abs(p[0] - m[2]) < .03 && Math.abs(p[1] - m[3]) < .03,
                    "Video: " + m[2] + "/" + m[3] + " berechnet " + p[0] + "/" + p[1]);
        }
        for (float deg = -40; deg <= 40; deg += 5) {
            float r = (float) Math.toRadians(deg);
            // Die weggekippte Kante bleibt stehen, die nahe Seite rutscht hinter den Rand
            float far = r > 0 ? 0 : 1, near = 1 - far;
            require(Math.abs(at(far, .3f, r, 0)[0] - far) < 1e-5 && Math.abs(at(far, .3f, r, 0)[1] - .3f) < 1e-5, "Ferne Kante fest");
            require(Math.abs(at(.3f, far, 0, r)[1] - far) < 1e-5, "Ferne Kante oben/unten fest");
            if (deg != 0) {
                float edge = at(near, .5f, r, 0)[0];
                if (Math.abs(deg) >= 20) require(near == 1 ? edge < .99 : edge > .01, "Nahe Seite ist abgeschnitten");
                require(near == 1 ? edge < 1.01 : edge > -.01, "Nahe Seite: höchstens 1 % dunkler Rand");
                require(at(near, 0, r, 0)[1] < 0 && at(near, 1, r, 0)[1] > 1, "Nahe Seite schmaler: dunkler Streifen oben und unten");
            }
            // Spiegelbildlich
            require(Math.abs(at(.2f, .4f, r, 0)[0] - (1 - at(.8f, .4f, -r, 0)[0])) < 1e-4, "Links wie rechts");
        }
        // Gekippt und dabei etwas vorgeneigt (Aufnahme vom Pixel 10): Die weggekippte Kante steht senkrecht, nichts lehnt sich schief
        for (int side = -1; side <= 1; side += 2) for (float lean = -10; lean <= 10; lean += 2) {
            float roll = side * (float) Math.toRadians(35), pitch = (float) Math.toRadians(lean);
            float far = side > 0 ? 0 : 1;
            for (float y = 0; y <= 1; y += .25f) require(Math.abs(at(far, y, roll, pitch)[0] - far) < 1e-5, "Kante lehnt sich bei " + lean + "°");
            require(Math.abs(at(.5f, .5f, roll, pitch)[1] - .5f) < 1e-5, "Mitte bleibt auf halber Höhe");
        }
        // Stufenlos zwischen den Achsen
        for (float r = 0; r < 1.2f; r += .01f) require(Math.abs(Plane3d.main(.5f * r, .5f) - Plane3d.main(.5f * (r + .01f), .5f)) < .02f, "Nebenwinkel ohne Sprung");
        // Kein Sprung, wenn eine Achse beim Kippen durch null geht
        float e = 1e-4f;
        for (float x = 0; x <= 1; x += .5f) for (float y = 0; y <= 1; y += .5f) {
            float[] p = at(x, y, .5f, e), q = at(x, y, .5f, -e);
            require(Math.hypot(p[0] - q[0], p[1] - q[1]) < 1e-3, "Kein Sprung bei vor/zurück = 0");
            p = at(x, y, e, .5f);
            q = at(x, y, -e, .5f);
            require(Math.hypot(p[0] - q[0], p[1] - q[1]) < 1e-3, "Kein Sprung bei links/rechts = 0");
        }
        require(Math.abs(at(0, 0, -3f, 0)[0] - at(0, 0, -Plane3d.MAX_ANGLE, 0)[0]) < 1e-6, "Winkel begrenzt");
        require(Plane3d.feather(0, 0, W) == 0 && Plane3d.feather(.5f, .5f, W) <= Plane3d.FEATHER * W + 1e-3, "Weicher Rand");

        // Winkel aus dem Sensor: gleiche Richtung wie der Kippwert, aber ohne Deckel bei 23°
        TiltTracker t = new TiltTracker();
        t.update(new float[] {0, 0, 0, 1}, 0);
        for (int deg = 5; deg <= 35; deg += 5) {
            double h = Math.toRadians(deg) / 2;
            t.update(new float[] {0, (float) Math.sin(h), 0, (float) Math.cos(h)}, deg * 1_000_000L);
            require(Math.signum(t.angleX()) == Math.signum(t.x()) && t.x() != 0, "Winkel und Kippwert gleiche Richtung");
            require(Math.abs(Math.abs(Math.toDegrees(t.angleX())) - (deg - .65)) < .1, "Winkel " + deg + "° ist " + Math.toDegrees(t.angleX()));
            require(t.angleY() == 0, "Andere Achse ruhig");
        }
        t.reset();
        require(t.angleX() == 0, "Zurückgesetzt");
        System.out.println("PlaneCheck: " + passed + " Prüfungen bestanden");
    }
}
