package de.auria.kipphintergrund;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** Schlichte, selbst gezeichnete Zeichen für die Suchleiste (neu in 0.50): Lupe, Mikrofon, Kamera-Suche. */
final class Glyph extends Drawable {
    static final int SEARCH = 0;
    static final int MIC = 1;
    static final int LENS = 2;

    private final int kind;
    private final int size;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    Glyph(int kind, int size, int color) {
        this.kind = kind;
        this.size = size;
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    /** Gezeichnet auf einem Feld von 24 × 24. */
    @Override public void draw(Canvas canvas) {
        canvas.save();
        canvas.translate(getBounds().exactCenterX() - size / 2f, getBounds().exactCenterY() - size / 2f);
        canvas.scale(size / 24f, size / 24f);
        paint.setStrokeWidth(2f);
        paint.setStyle(Paint.Style.STROKE);
        switch (kind) {
            case MIC:
                canvas.drawRoundRect(9f, 3f, 15f, 14f, 3f, 3f, paint);
                canvas.drawArc(5.5f, 5f, 18.5f, 18f, 0f, 180f, false, paint);
                canvas.drawLine(12f, 18f, 12f, 21f, paint);
                break;
            case LENS:
                canvas.drawLines(new float[] {4f, 9f, 4f, 4f, 4f, 4f, 9f, 4f, 15f, 4f, 20f, 4f, 20f, 4f, 20f, 9f,
                        20f, 15f, 20f, 20f, 20f, 20f, 15f, 20f, 9f, 20f, 4f, 20f, 4f, 20f, 4f, 15f}, paint);
                canvas.drawCircle(12f, 12f, 3.2f, paint);
                break;
            default:
                canvas.drawCircle(10.5f, 10.5f, 6.5f, paint);
                canvas.drawLine(15.5f, 15.5f, 21f, 21f, paint);
                break;
        }
        canvas.restore();
    }

    @Override public int getIntrinsicWidth() { return size; }

    @Override public int getIntrinsicHeight() { return size; }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }

    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }

    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
