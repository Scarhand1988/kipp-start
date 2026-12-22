package de.auria.kipphintergrund;

import android.content.Context;
import android.graphics.Matrix;
import android.view.MotionEvent;
import android.widget.FrameLayout;

/** Inhalt des Startbildschirms, der beim Kippen auf dem Nullpunkt stehen bleibt (neu in 0.49, Rechnung in Plane3d). */
final class PlaneLayout extends FrameLayout {
    private final Matrix matrix = new Matrix();
    private final float[] content = new float[8];
    private final float[] glass = new float[8];
    private final float[] point = new float[2];
    private float angleX;
    private float angleY;
    private float touchX;
    private float touchY;

    PlaneLayout(Context context) {
        super(context);
    }

    void setPlane(float x, float y) {
        if (getWidth() <= 0 || getHeight() <= 0 || Plane3d.flat(x, y)) x = y = 0f;
        if (x == angleX && y == angleY) return;
        angleX = x;
        angleY = y;
        if (x == 0f && y == 0f) {
            setAnimationMatrix(null);
            return;
        }
        Plane3d.corners(getWidth(), getHeight(), x, y, content, glass);
        setAnimationMatrix(matrix.setPolyToPoly(content, 0, glass, 0, 4) ? matrix : null);
    }

    /** Ein Tipp trifft, was unter dem Finger zu sehen ist. Der Versatz gilt für die ganze Berührung, damit Wischen gleich weit bleibt. */
    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            touchX = touchY = 0f;
            if (angleX != 0f || angleY != 0f) {
                Plane3d.toContent(event.getX(), event.getY(), getWidth(), getHeight(), angleX, angleY, point, 0);
                touchX = point[0] - event.getX();
                touchY = point[1] - event.getY();
            }
        }
        if (touchX == 0f && touchY == 0f) return super.dispatchTouchEvent(event);
        event.offsetLocation(touchX, touchY);
        boolean handled = super.dispatchTouchEvent(event);
        event.offsetLocation(-touchX, -touchY);
        return handled;
    }
}
