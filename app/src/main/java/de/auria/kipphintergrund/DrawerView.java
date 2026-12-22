package de.auria.kipphintergrund;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * App-Übersicht mit Suche (neu in 0.12): Wischen nach oben öffnet sie. Seit 0.50 aufgebaut wie beim Pixel-Launcher:
 * dunkles Blatt, Suchfeld, eine Reihe oft gestarteter Apps, darunter „Alle Apps“ alphabetisch in 5 Spalten.
 */
final class DrawerView extends FrameLayout {
    interface Callbacks {
        void onDrawerAppClick(IconView view);

        boolean onDrawerAppLongClick(IconView view);

        /** Übersicht geöffnet oder geschlossen (0.15: Kipp-Effekt der Symbole dabei aussetzen). */
        void onDrawerOpenChanged();
    }

    private final Callbacks callbacks;
    private final int iconSize;
    private final float density;
    private final int slop;
    private final EditText search;
    private final ListView list;
    private final RowAdapter adapter = new RowAdapter();
    private final LinearLayout column;
    private List<AppIndex.App> all = new ArrayList<>();
    private List<AppIndex.App> recent = new ArrayList<>();
    private final ArrayList<AppIndex.App> shown = new ArrayList<>();
    private boolean searching;
    private boolean open;
    private float downY;
    private boolean closing;

    DrawerView(Context context, int iconSize, Callbacks callbacks) {
        super(context);
        this.callbacks = callbacks;
        this.iconSize = iconSize;
        density = context.getResources().getDisplayMetrics().density;
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        setBackgroundColor(0xB3000000); // Startbildschirm hinter dem Blatt tritt zurück
        setClickable(true);
        setVisibility(GONE);

        column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable paper = new android.graphics.drawable.GradientDrawable();
        paper.setColor(0xFF121615);
        float round = 28 * density;
        paper.setCornerRadii(new float[] {round, round, round, round, 0, 0, 0, 0});
        column.setBackground(paper);
        addView(column, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));

        View handle = new View(context);
        android.graphics.drawable.GradientDrawable bar = new android.graphics.drawable.GradientDrawable();
        bar.setColor(0xFFC4C7C5);
        bar.setCornerRadius(2 * density);
        handle.setBackground(bar);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(Math.round(32 * density), Math.round(4 * density));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.topMargin = Math.round(17 * density);
        column.addView(handle, handleParams);

        search = new EditText(context);
        search.setHint("Apps suchen");
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(EditorInfo.IME_ACTION_GO);
        search.setTextColor(0xFFE3E3E3);
        search.setHintTextColor(0xFF9AA09D);
        search.setTextSize(16);
        search.setGravity(Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable field = new android.graphics.drawable.GradientDrawable();
        field.setColor(0xFF282C2B);
        field.setCornerRadius(24 * density);
        search.setBackground(field);
        search.setCompoundDrawablePadding(Math.round(12 * density));
        search.setCompoundDrawablesRelativeWithIntrinsicBounds(
                new Glyph(Glyph.SEARCH, Math.round(22 * density), 0xFFC4C7C5), null, null, null);
        int pad = Math.round(18 * density);
        search.setPadding(pad, 0, pad, 0);
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, Math.round(48 * density));
        searchParams.setMargins(Math.round(LauncherMath.SEARCH_SIDE_DP * density), Math.round(22 * density),
                Math.round(LauncherMath.SEARCH_SIDE_DP * density), Math.round(12 * density));
        column.addView(search, searchParams);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override public void afterTextChanged(Editable s) {
                filter(s.toString());
            }
        });
        search.setOnEditorActionListener((view, action, event) -> action == EditorInfo.IME_ACTION_GO && launchFirst());

        list = new ListView(context);
        list.setDivider(null);
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setClipToPadding(false);
        list.setVerticalScrollBarEnabled(false);
        list.setOverScrollMode(OVER_SCROLL_NEVER);
        list.setItemsCanFocus(true);
        list.setAdapter(adapter);
        column.addView(list, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
    }

    void setInsets(int top, int bottom) {
        // Das Blatt beginnt unter der Statusleiste
        LayoutParams params = (LayoutParams) column.getLayoutParams();
        params.topMargin = top;
        column.setLayoutParams(params);
        int side = Math.round(LauncherMath.PAGE_SIDE_DP * density);
        list.setPadding(side, 0, side, bottom + Math.round(16 * density));
    }

    /** 0.50: oft gestartete Apps für die obere Reihe (leer = keine Reihe). */
    void setRecent(List<AppIndex.App> apps) {
        recent = apps;
        adapter.notifyDataSetChanged();
    }

    void setApps(List<AppIndex.App> apps) {
        all = apps;
        filter(search.getText().toString());
    }

    boolean isOpen() {
        return open;
    }

    void open(boolean keyboard) {
        if (open) return;
        open = true;
        closing = false;
        callbacks.onDrawerOpenChanged();
        setVisibility(VISIBLE);
        animate().cancel();
        setAlpha(0f);
        setTranslationY(getHeight() > 0 ? getHeight() * .25f : 400 * density);
        animate().alpha(1f).translationY(0f).setDuration(260).withEndAction(null).start();
        list.setSelection(0);
        if (keyboard) {
            search.requestFocus();
            search.postDelayed(() -> {
                InputMethodManager ime = getContext().getSystemService(InputMethodManager.class);
                if (ime != null) ime.showSoftInput(search, InputMethodManager.SHOW_IMPLICIT);
            }, 120);
        }
    }

    void close(boolean animate) {
        if (!open) return;
        open = false;
        callbacks.onDrawerOpenChanged();
        InputMethodManager ime = getContext().getSystemService(InputMethodManager.class);
        if (ime != null) ime.hideSoftInputFromWindow(getWindowToken(), 0);
        search.clearFocus();
        animate().cancel();
        if (animate) {
            closing = true;
            animate().alpha(0f).translationY(getHeight() * .25f).setDuration(200).withEndAction(() -> {
                closing = false;
                setVisibility(GONE);
                search.setText("");
            }).start();
        } else {
            setVisibility(GONE);
            search.setText("");
        }
    }

    /** Ganz oben in der Liste nach unten wischen schließt die Übersicht. */
    @Override public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) downY = ev.getY();
        if (ev.getActionMasked() == MotionEvent.ACTION_MOVE && !closing) {
            float dy = ev.getY() - downY;
            if (dy > slop * 3 && !list.canScrollVertically(-1)) return true;
        }
        return false;
    }

    @Override public boolean onTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_UP && ev.getY() - downY > 60 * density) {
            close(true);
        }
        return true;
    }

    /** Tastatur „Los“: erstes Suchergebnis starten. */
    private boolean launchFirst() {
        if (shown.isEmpty()) return false;
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            if (!(row instanceof LinearLayout)) continue;
            callbacks.onDrawerAppClick((IconView) ((LinearLayout) row).getChildAt(0));
            break;
        }
        return true;
    }

    private void filter(String query) {
        String q = query.trim().toLowerCase(Locale.ROOT);
        shown.clear();
        searching = !q.isEmpty();
        for (AppIndex.App app : all) {
            if (q.isEmpty() || app.search.contains(q)) shown.add(app);
        }
        adapter.notifyDataSetChanged();
    }

    /** Zeilen: [oft gestartet] [Überschrift] Apps zu je COLUMNS; beim Suchen nur die Treffer. */
    private final class RowAdapter extends BaseAdapter {
        private int extra() {
            return searching ? 0 : recent.isEmpty() ? 1 : 2;
        }

        @Override public int getCount() {
            return extra() + LauncherMath.rows(shown.size(), LauncherMath.COLUMNS);
        }

        @Override public Object getItem(int position) {
            return position;
        }

        @Override public long getItemId(int position) {
            return position;
        }

        @Override public int getViewTypeCount() {
            return 2;
        }

        @Override public int getItemViewType(int position) {
            return position == extra() - 1 ? 1 : 0;
        }

        @Override public boolean areAllItemsEnabled() {
            return false;
        }

        @Override public boolean isEnabled(int position) {
            return false; // die Symbole selbst nehmen das Antippen an
        }

        @Override public View getView(int position, View convertView, ViewGroup parent) {
            if (getItemViewType(position) == 1) return convertView instanceof TextView ? convertView : heading();
            boolean top = position < extra();
            List<AppIndex.App> source = top ? recent : shown;
            int start = top ? 0 : (position - extra()) * LauncherMath.COLUMNS;
            LinearLayout row = convertView instanceof LinearLayout ? (LinearLayout) convertView : row();
            for (int i = 0; i < LauncherMath.COLUMNS; i++) {
                IconView view = (IconView) row.getChildAt(i);
                AppIndex.App app = start + i < source.size() ? source.get(start + i) : null;
                view.bind(app, true);
                view.setVisibility(app == null ? INVISIBLE : VISIBLE);
            }
            return row;
        }

        private LinearLayout row() {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int i = 0; i < LauncherMath.COLUMNS; i++) {
                IconView view = new IconView(getContext(), iconSize);
                view.setOnClickListener(v -> callbacks.onDrawerAppClick((IconView) v));
                view.setOnLongClickListener(v -> callbacks.onDrawerAppLongClick((IconView) v));
                row.addView(view, new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f));
            }
            row.setLayoutParams(new AbsListView.LayoutParams(AbsListView.LayoutParams.MATCH_PARENT,
                    Math.round(LauncherMath.DRAWER_ROW_DP * density)));
            return row;
        }

        private TextView heading() {
            TextView view = new TextView(getContext());
            view.setText("Alle Apps");
            view.setTextSize(14);
            view.setTextColor(0xFFC4C7C5);
            view.setGravity(Gravity.CENTER);
            view.setLayoutParams(new AbsListView.LayoutParams(AbsListView.LayoutParams.MATCH_PARENT, Math.round(46 * density)));
            return view;
        }
    }
}
