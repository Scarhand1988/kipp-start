package de.auria.kipphintergrund;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Suchleiste unter dem Dock (neu in 0.50): Tippen sucht, rechts Sprachsuche und Kamera-Suche. */
final class SearchBar extends LinearLayout {
    interface Callbacks {
        void onSearch();

        void onVoiceSearch();

        void onLens();
    }

    private static final int TINT = 0xFFE3E3E3;
    private final float density;
    private final ImageView lens;

    SearchBar(Context context, Callbacks callbacks) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xF2282C2B);
        background.setCornerRadius(100 * density);
        setBackground(background);
        setPadding(dp(16), 0, dp(6), 0);
        setContentDescription("Suchen");
        setOnClickListener(v -> callbacks.onSearch());

        ImageView search = new ImageView(context);
        search.setImageDrawable(new Glyph(Glyph.SEARCH, dp(24), TINT));
        search.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        addView(search, new LayoutParams(dp(24), dp(24)));
        addView(new View(context), new LayoutParams(0, 1, 1f));
        addView(button(Glyph.MIC, "Sprachsuche", callbacks::onVoiceSearch), new LayoutParams(dp(48), LayoutParams.MATCH_PARENT));
        lens = button(Glyph.LENS, "Mit der Kamera suchen", callbacks::onLens);
        addView(lens, new LayoutParams(dp(48), LayoutParams.MATCH_PARENT));
    }

    /** Nur zeigen, wenn es auf dem Handy eine App dafür gibt. */
    void setLensAvailable(boolean available) {
        lens.setVisibility(available ? VISIBLE : GONE);
    }

    private ImageView button(int kind, String description, Runnable action) {
        ImageView view = new ImageView(getContext());
        view.setImageDrawable(new Glyph(kind, dp(24), TINT));
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setContentDescription(description);
        view.setOnClickListener(v -> action.run());
        return view;
    }

    private int dp(float value) {
        return Math.round(value * density);
    }
}
