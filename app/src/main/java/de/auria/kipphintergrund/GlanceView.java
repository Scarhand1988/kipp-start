package de.auria.kipphintergrund;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** „Auf einen Blick“ (neu in 0.50): Datum oben links auf der ersten Seite; Antippen öffnet den Kalender. */
final class GlanceView extends View {
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics metrics = new Paint.FontMetrics();
    private final float left;
    private final float slack;
    private String date = "";
    private final Runnable next = this::refresh;

    GlanceView(Context context) {
        super(context);
        float density = context.getResources().getDisplayMetrics().density;
        left = 10 * density;
        slack = 16 * density;
        text.setColor(0xFFFFFFFF);
        text.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, LauncherMath.GLANCE_SP,
                context.getResources().getDisplayMetrics()));
        // Auf Pixel-Handys die Google-Schrift, sonst die Systemschrift
        text.setTypeface(Typeface.create(Typeface.create("google-sans-text", Typeface.NORMAL), 600, false));
        text.setShadowLayer(3 * density, 0, density, 0x66000000);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refresh();
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(next);
        super.onDetachedFromWindow();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        removeCallbacks(next);
        if (visibility == VISIBLE) refresh();
    }

    private void refresh() {
        removeCallbacks(next);
        Locale locale = Locale.getDefault();
        long now = System.currentTimeMillis();
        String value = new SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, "EEEdMMM"), locale).format(new Date(now));
        if (!value.equals(date)) {
            date = value;
            setContentDescription(value);
            invalidate();
        }
        // Zur vollen Minute nachsehen kostet nichts Spürbares und trifft Mitternacht und Zeitumstellung sicher
        if (getWindowVisibility() == VISIBLE && isAttachedToWindow()) postDelayed(next, LauncherMath.clockDelay(now));
    }

    /** Nur das Datum selbst nimmt das Antippen an; daneben gilt die Stelle als leer. */
    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && !hits(event.getX(), event.getY())) return false;
        return super.onTouchEvent(event);
    }

    boolean hits(float x, float y) {
        return x <= left + text.measureText(date) + slack && Math.abs(y - getHeight() / 2f) <= text.getTextSize() / 2f + slack;
    }

    @Override protected void onDraw(Canvas canvas) {
        text.getFontMetrics(metrics);
        canvas.drawText(date, left, getHeight() / 2f - (metrics.ascent + metrics.descent) / 2f, text);
    }
}
