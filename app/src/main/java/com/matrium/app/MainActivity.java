package com.matrium.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {

    private static final int MIN_DIM = 1;
    private static final int MAX_DIM = 6;

    private static final String FONT_BLACK = "sans-serif-black";
    private static final String FONT_MEDIUM = "sans-serif-medium";
    private static final String FONT_MONO = "monospace";

    private static final int[] STRIP_COLORS = {R.color.coral, R.color.mustard,
            R.color.teal, R.color.blue, R.color.plum, R.color.olive};

    private int paper;
    private int paperDeep;
    private int surface;
    private int surfaceWarm;
    private int ink;
    private int muted;
    private int line;
    private int coral;
    private int teal;
    private int mustard;
    private int blue;
    private int plum;
    private int olive;
    private int brick;
    private int slate;
    private int terminal;
    private int terminalLine;
    private int terminalTextColor;
    private int terminalMuted;
    private int terminalAccent;
    private int terminalWarm;
    private int terminalGreen;
    private int terminalRed;

    private final String[][] valuesA = new String[MAX_DIM][MAX_DIM];
    private final String[][] valuesB = new String[MAX_DIM][MAX_DIM];
    private final EditText[][] cells = new EditText[MAX_DIM][MAX_DIM];

    private int rowsA = 3;
    private int colsA = 3;
    private int rowsB = 3;
    private int colsB = 3;
    private char active = 'A';

    private LinearLayout matrixPanel;
    private TextView tabAView;
    private TextView tabBView;
    private TextView rowsValueView;
    private TextView colsValueView;
    private TextView rowsMinusView;
    private TextView rowsPlusView;
    private TextView colsMinusView;
    private TextView colsPlusView;
    private ScrollView pageScroll;
    private ScrollView terminalScroll;
    private TextView terminalView;
    private View terminalCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadColors();
        configureWindow();
        setContentView(buildScreen());
        renderInitialTerminal();
    }

    private void loadColors() {
        paper = getColor(R.color.paper);
        paperDeep = getColor(R.color.paper_deep);
        surface = getColor(R.color.surface);
        surfaceWarm = getColor(R.color.surface_warm);
        ink = getColor(R.color.ink);
        muted = getColor(R.color.muted);
        line = getColor(R.color.line);
        coral = getColor(R.color.coral);
        teal = getColor(R.color.teal);
        mustard = getColor(R.color.mustard);
        blue = getColor(R.color.blue);
        plum = getColor(R.color.plum);
        olive = getColor(R.color.olive);
        brick = getColor(R.color.brick);
        slate = getColor(R.color.slate);
        terminal = getColor(R.color.terminal);
        terminalLine = getColor(R.color.terminal_line);
        terminalTextColor = getColor(R.color.terminal_text);
        terminalMuted = getColor(R.color.terminal_muted);
        terminalAccent = getColor(R.color.terminal_accent);
        terminalWarm = getColor(R.color.terminal_warm);
        terminalGreen = getColor(R.color.terminal_green);
        terminalRed = getColor(R.color.terminal_red);
    }

    private void configureWindow() {
        Window window = getWindow();
        window.setStatusBarColor(paper);
        window.setNavigationBarColor(ink);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    }

    // ---------------------------------------------------------------------
    // Screen construction
    // ---------------------------------------------------------------------

    private View buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(paper);

        root.addView(buildHeader(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(buildColorStrip(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        pageScroll = new ScrollView(this);
        pageScroll.setFillViewport(true);
        pageScroll.setClipToPadding(false);
        pageScroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(14), dp(16), dp(24));
        pageScroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        content.addView(buildMatrixCard());
        content.addView(buildOperationCard());
        terminalCard = buildTerminalCard();
        content.addView(terminalCard);
        content.addView(buildFooter());

        root.addView(pageScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return root;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(13), dp(18), dp(11));
        header.setBackgroundColor(paper);

        LogoMView logo = new LogoMView(this);
        header.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(12), 0, dp(8), 0);

        TextView wordmark = new TextView(this);
        SpannableString word = new SpannableString("matrium.");
        word.setSpan(new ForegroundColorSpan(coral), 7, 8,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        wordmark.setText(word);
        wordmark.setTextColor(ink);
        wordmark.setTextSize(27);
        wordmark.setTypeface(Typeface.create(FONT_BLACK, Typeface.NORMAL));
        wordmark.setLetterSpacing(0.01f);
        wordmark.setIncludeFontPadding(false);
        titles.addView(wordmark);

        TextView subtitle = new TextView(this);
        subtitle.setText("MATRIX LAB · RUMUS LENGKAP");
        subtitle.setTextColor(muted);
        subtitle.setTextSize(9);
        subtitle.setTypeface(Typeface.create(FONT_MEDIUM, Typeface.NORMAL));
        subtitle.setLetterSpacing(0.14f);
        subtitle.setIncludeFontPadding(false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(3);
        titles.addView(subtitle, subLp);

        header.addView(titles, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView badge = new TextView(this);
        badge.setText("1.0");
        badge.setTextColor(surface);
        badge.setTextSize(10);
        badge.setTypeface(Typeface.create(FONT_MEDIUM, Typeface.BOLD));
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(9), dp(5), dp(9), dp(5));
        badge.setBackground(roundBg(teal, 8));
        header.addView(badge);
        return header;
    }

    private View buildColorStrip() {
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        for (int colorRes : STRIP_COLORS) {
            View segment = new View(this);
            segment.setBackgroundColor(getColor(colorRes));
            strip.addView(segment, new LinearLayout.LayoutParams(0, dp(4), 1f));
        }
        return strip;
    }

    private View buildMatrixCard() {
        LinearLayout card = standardCard();
        card.addView(sectionHeader("01", "Matriks",
                "isi sel kosong · pilih A atau B", coral));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(0, dp(2), 0, dp(4));

        tabAView = makeTab();
        tabBView = makeTab();
        LinearLayout.LayoutParams tabALp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        tabALp.rightMargin = dp(4);
        LinearLayout.LayoutParams tabBLp = new LinearLayout.LayoutParams(0, dp(42), 1f);
        tabBLp.leftMargin = dp(4);
        tabs.addView(tabAView, tabALp);
        tabs.addView(tabBView, tabBLp);
        card.addView(tabs);

        LinearLayout dims = new LinearLayout(this);
        dims.setOrientation(LinearLayout.HORIZONTAL);
        dims.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams dimsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dimsLp.topMargin = dp(8);
        card.addView(dims, dimsLp);

        LinearLayout rowsStepper = buildStepper("BARIS", true);
        LinearLayout colsStepper = buildStepper("KOLOM", false);
        LinearLayout.LayoutParams rowsLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rowsLp.rightMargin = dp(5);
        LinearLayout.LayoutParams colsLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        colsLp.leftMargin = dp(5);
        dims.addView(rowsStepper, rowsLp);
        dims.addView(colsStepper, colsLp);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.topMargin = dp(10);
        card.addView(actions, actionsLp);

        TextView example = makeSmallAction("isi contoh", mustard, ink);
        example.setOnClickListener(v -> loadExample());
        TextView clear = makeSmallAction("kosongkan", surfaceWarm, ink);
        clear.setOnClickListener(v -> clearActiveMatrix());
        LinearLayout.LayoutParams exampleLp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        exampleLp.rightMargin = dp(4);
        LinearLayout.LayoutParams clearLp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        clearLp.leftMargin = dp(4);
        actions.addView(example, exampleLp);
        actions.addView(clear, clearLp);

        matrixPanel = new LinearLayout(this);
        matrixPanel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = dp(12);
        card.addView(matrixPanel, panelLp);

        TextView caption = new TextView(this);
        caption.setText("maksimum 6 × 6  ·  sel kosong dianggap 0");
        caption.setTextColor(muted);
        caption.setTextSize(10);
        caption.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams captionLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        captionLp.topMargin = dp(8);
        card.addView(caption, captionLp);

        rebuildGrid();
        updateTabs();
        updateDimensionUi();
        return card;
    }

    private View buildOperationCard() {
        LinearLayout card = standardCard();
        card.addView(sectionHeader("02", "Operasi",
                "pilih satu · rumus dicetak di terminal", teal));

        addOperationRow(card,
                operationTile("det(A)", "determinan", coral, surface, () -> runOperation("det")),
                operationTile("A^-1", "invers", teal, surface, () -> runOperation("inv")));
        addOperationRow(card,
                operationTile("A^T", "transpose", blue, surface, () -> runOperation("trans")),
                operationTile("rank(A)", "rank", plum, surface, () -> runOperation("rank")));
        addOperationRow(card,
                operationTile("A + B", "penjumlahan", olive, surface, () -> runOperation("add")),
                operationTile("A − B", "pengurangan", mustard, ink, () -> runOperation("sub")));
        addOperationRow(card,
                operationTile("A × B", "perkalian", brick, surface, () -> runOperation("mul")),
                operationTile("tr(A)", "trace", slate, surface, () -> runOperation("trace")));
        return card;
    }

    private View buildTerminalCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundBg(terminal, 18));
        card.setClipToOutline(true);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(16), dp(13), dp(12), dp(11));

        head.addView(dot(coral));
        head.addView(dot(mustard));
        head.addView(dot(teal));

        TextView label = new TextView(this);
        label.setText("TERMINAL");
        label.setTextColor(terminalTextColor);
        label.setTextSize(10);
        label.setTypeface(Typeface.create(FONT_MONO, Typeface.BOLD));
        label.setLetterSpacing(0.18f);
        label.setPadding(dp(11), 0, 0, 0);
        head.addView(label);

        head.addView(new Space(this), new LinearLayout.LayoutParams(0, 1, 1f));

        TextView copy = new TextView(this);
        copy.setText("SALIN");
        copy.setTextColor(terminalAccent);
        copy.setTextSize(8);
        copy.setTypeface(Typeface.create(FONT_MONO, Typeface.BOLD));
        copy.setLetterSpacing(0.12f);
        copy.setGravity(Gravity.CENTER);
        copy.setPadding(dp(8), dp(6), dp(4), dp(6));
        copy.setClickable(true);
        copy.setFocusable(true);
        copy.setOnClickListener(v -> copyTerminal());
        head.addView(copy);

        TextView clear = new TextView(this);
        clear.setText("HAPUS");
        clear.setTextColor(mustard);
        clear.setTextSize(8);
        clear.setTypeface(Typeface.create(FONT_MONO, Typeface.BOLD));
        clear.setLetterSpacing(0.12f);
        clear.setGravity(Gravity.CENTER);
        clear.setPadding(dp(8), dp(6), dp(4), dp(6));
        clear.setClickable(true);
        clear.setFocusable(true);
        clear.setOnClickListener(v -> {
            hideKeyboard();
            renderInitialTerminal();
        });
        head.addView(clear);

        card.addView(head, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(divider(terminalLine), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // The terminal lives inside the page ScrollView. A plain nested
        // ScrollView would lose vertical drags to the page, so claim the
        // gesture on ACTION_DOWN and release it when the finger is lifted.
        terminalScroll = new ScrollView(this) {
            @Override
            public boolean dispatchTouchEvent(MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN && getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                } else if (action == MotionEvent.ACTION_UP
                        || action == MotionEvent.ACTION_CANCEL) {
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(false);
                    }
                }
                return super.dispatchTouchEvent(event);
            }
        };
        terminalScroll.setFillViewport(false);
        terminalScroll.setVerticalScrollBarEnabled(true);
        terminalScroll.setScrollbarFadingEnabled(false);
        terminalScroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);

        terminalView = new TextView(this);
        terminalView.setTextColor(terminalTextColor);
        terminalView.setTextSize(12);
        terminalView.setTypeface(Typeface.create(FONT_MONO, Typeface.NORMAL));
        terminalView.setLineSpacing(dp(3), 1f);
        terminalView.setPadding(dp(16), dp(14), dp(16), dp(18));
        terminalView.setBackgroundColor(Color.TRANSPARENT);
        terminalView.setLinkTextColor(terminalAccent);
        terminalScroll.addView(terminalView, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        terminalScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(430)));
        card.addView(terminalScroll);

        return card;
    }

    private View buildFooter() {
        TextView footer = new TextView(this);
        footer.setText("dibuat untuk belajar matriks  ·  matrium 1.0");
        footer.setTextColor(muted);
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(4), 0, 0);
        footer.setLetterSpacing(0.04f);
        return footer;
    }

    // ---------------------------------------------------------------------
    // Building blocks
    // ---------------------------------------------------------------------

    private LinearLayout standardCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        card.setBackground(roundBg(surface, 18, line, 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(14);
        card.setLayoutParams(lp);
        return card;
    }

    private View sectionHeader(String number, String title, String subtitle, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView badge = new TextView(this);
        badge.setText(number);
        badge.setTextColor(surface);
        badge.setTextSize(10);
        badge.setTypeface(Typeface.create(FONT_MONO, Typeface.BOLD));
        badge.setGravity(Gravity.CENTER);
        badge.setPadding(dp(8), dp(5), dp(8), dp(5));
        badge.setBackground(roundBg(color, 8));
        row.addView(badge);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(10), 0, 0, 0);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(ink);
        titleView.setTextSize(18);
        titleView.setTypeface(Typeface.create(FONT_BLACK, Typeface.NORMAL));
        titleView.setIncludeFontPadding(false);
        texts.addView(titleView);

        TextView subView = new TextView(this);
        subView.setText(subtitle);
        subView.setTextColor(muted);
        subView.setTextSize(11);
        subView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(2);
        texts.addView(subView, subLp);

        row.addView(texts);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.bottomMargin = dp(12);
        row.setLayoutParams(rowLp);
        return row;
    }

    private TextView makeTab() {
        TextView tab = new TextView(this);
        tab.setGravity(Gravity.CENTER);
        tab.setTextSize(12);
        tab.setTypeface(Typeface.create(FONT_MEDIUM, Typeface.BOLD));
        tab.setClickable(true);
        tab.setFocusable(true);
        tab.setOnClickListener(v -> {
            if (tab == tabAView) {
                setActiveMatrix('A');
            } else {
                setActiveMatrix('B');
            }
        });
        return tab;
    }

    private LinearLayout buildStepper(String label, boolean forRows) {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(muted);
        labelView.setTextSize(9);
        labelView.setTypeface(Typeface.create(FONT_MEDIUM, Typeface.BOLD));
        labelView.setLetterSpacing(0.12f);
        labelView.setIncludeFontPadding(false);
        labelView.setPadding(dp(2), 0, 0, dp(4));
        wrap.addView(labelView);

        LinearLayout control = new LinearLayout(this);
        control.setOrientation(LinearLayout.HORIZONTAL);
        control.setGravity(Gravity.CENTER_VERTICAL);
        control.setPadding(dp(3), dp(3), dp(3), dp(3));
        control.setBackground(roundBg(paperDeep, 10, line, 1));

        TextView minus = stepperButton("−");
        TextView value = new TextView(this);
        value.setTextColor(ink);
        value.setTextSize(17);
        value.setTypeface(Typeface.create(FONT_BLACK, Typeface.NORMAL));
        value.setGravity(Gravity.CENTER);
        value.setIncludeFontPadding(false);
        TextView plus = stepperButton("+");

        if (forRows) {
            rowsMinusView = minus;
            rowsValueView = value;
            rowsPlusView = plus;
        } else {
            colsMinusView = minus;
            colsValueView = value;
            colsPlusView = plus;
        }

        minus.setOnClickListener(v -> changeDimension(forRows, -1));
        plus.setOnClickListener(v -> changeDimension(forRows, 1));

        control.addView(minus, new LinearLayout.LayoutParams(dp(32), dp(32)));
        control.addView(value, new LinearLayout.LayoutParams(0, dp(32), 1f));
        control.addView(plus, new LinearLayout.LayoutParams(dp(32), dp(32)));
        wrap.addView(control, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return wrap;
    }

    private TextView stepperButton(String text) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(ink);
        button.setTextSize(20);
        button.setTypeface(Typeface.create(FONT_BLACK, Typeface.NORMAL));
        button.setGravity(Gravity.CENTER);
        button.setIncludeFontPadding(false);
        button.setClickable(true);
        button.setFocusable(true);
        button.setBackground(rippleBg(surface, 8, line, 1, withAlpha(ink, 30)));
        return button;
    }

    private TextView makeSmallAction(String text, int fill, int textColor) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(textColor);
        button.setTextSize(11);
        button.setTypeface(Typeface.create(FONT_MEDIUM, Typeface.BOLD));
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        button.setFocusable(true);
        button.setBackground(rippleBg(fill, 10,
                fill == surfaceWarm ? line : fill, 1, withAlpha(textColor, 35)));
        return button;
    }

    private View operationTile(String main, String sub, int fill, int textColor,
                               Runnable action) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(8), dp(6), dp(8), dp(6));
        tile.setClickable(true);
        tile.setFocusable(true);
        tile.setBackground(rippleBg(fill, 12, fill, 0,
                withAlpha(textColor == ink ? 0x000000 : 0xFFFFFF, 45)));
        tile.setContentDescription(main + ", " + sub);

        TextView mainView = new TextView(this);
        mainView.setText(main);
        mainView.setTextColor(textColor);
        mainView.setTextSize(15);
        mainView.setTypeface(Typeface.create(FONT_BLACK, Typeface.NORMAL));
        mainView.setGravity(Gravity.CENTER);
        mainView.setIncludeFontPadding(false);
        tile.addView(mainView);

        TextView subView = new TextView(this);
        subView.setText(sub);
        subView.setTextColor(withAlpha(textColor, 210));
        subView.setTextSize(9);
        subView.setTypeface(Typeface.create(FONT_MEDIUM, Typeface.NORMAL));
        subView.setLetterSpacing(0.04f);
        subView.setGravity(Gravity.CENTER);
        subView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(2);
        tile.addView(subView, subLp);

        tile.setOnClickListener(v -> {
            hideKeyboard();
            action.run();
        });
        return tile;
    }

    private void addOperationRow(LinearLayout card, View left, View right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.bottomMargin = dp(4);
        card.addView(row, rowLp);

        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, dp(58), 1f);
        leftLp.rightMargin = dp(4);
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, dp(58), 1f);
        rightLp.leftMargin = dp(4);
        row.addView(left, leftLp);
        row.addView(right, rightLp);
    }

    private View dot(int color) {
        View dot = new View(this);
        dot.setBackground(roundBg(color, 4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(8), dp(8));
        lp.rightMargin = dp(4);
        dot.setLayoutParams(lp);
        return dot;
    }

    private View divider(int color) {
        View divider = new View(this);
        divider.setBackgroundColor(color);
        return divider;
    }

    // ---------------------------------------------------------------------
    // Matrix grid
    // ---------------------------------------------------------------------

    private void rebuildGrid() {
        if (matrixPanel == null) {
            return;
        }
        matrixPanel.removeAllViews();

        TableLayout table = new TableLayout(this);
        table.setPadding(dp(8), dp(8), dp(8), dp(8));
        table.setBackground(roundBg(surfaceWarm, 14, line, 1));

        int cellW = dp(50);
        int cellH = dp(44);
        int labelW = dp(22);

        TableRow header = new TableRow(this);
        TextView corner = new TextView(this);
        corner.setLayoutParams(new TableRow.LayoutParams(labelW, dp(20)));
        header.addView(corner);
        for (int j = 0; j < activeCols(); j++) {
            TextView columnLabel = indexLabel(String.valueOf(j + 1), cellW, dp(20));
            header.addView(columnLabel);
        }
        table.addView(header);

        for (int i = 0; i < activeRows(); i++) {
            TableRow row = new TableRow(this);
            row.addView(indexLabel(String.valueOf(i + 1), labelW, cellH));

            for (int j = 0; j < activeCols(); j++) {
                EditText cell = new EditText(this);
                cell.setLayoutParams(new TableRow.LayoutParams(cellW, cellH));
                cell.setGravity(Gravity.CENTER);
                cell.setTextSize(15);
                cell.setTextColor(ink);
                cell.setHintTextColor(withAlpha(muted, 125));
                cell.setHint("0");
                cell.setSingleLine(true);
                cell.setIncludeFontPadding(false);
                cell.setPadding(0, 0, 0, 0);
                cell.setSelectAllOnFocus(true);
                cell.setInputType(InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
                        | InputType.TYPE_NUMBER_FLAG_SIGNED);
                cell.setImeOptions(EditorInfo.IME_ACTION_NEXT);
                cell.setHighlightColor(withAlpha(activeAccent(), 70));
                cell.setBackground(new InsetDrawable(cellBackground(activeAccent()), dp(2)));
                cell.setContentDescription("Matriks " + active + " baris " + (i + 1)
                        + " kolom " + (j + 1));

                String existing = valueAt(active, i, j);
                if (!TextUtils.isEmpty(existing)) {
                    cell.setText(existing);
                }
                cells[i][j] = cell;
                row.addView(cell);
            }
            table.addView(row);
        }

        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        hsv.setFillViewport(false);
        hsv.addView(table, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL));
        matrixPanel.addView(hsv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private TextView indexLabel(String text, int width, int height) {
        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(withAlpha(muted, 190));
        label.setTextSize(9);
        label.setTypeface(Typeface.create(FONT_MONO, Typeface.NORMAL));
        label.setGravity(Gravity.CENTER);
        label.setIncludeFontPadding(false);
        label.setLayoutParams(new TableRow.LayoutParams(width, height));
        return label;
    }

    private Drawable cellBackground(int accent) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused},
                roundBg(surface, 7, accent, 2));
        states.addState(new int[]{android.R.attr.state_pressed},
                roundBg(paper, 7, accent, 1));
        states.addState(new int[]{},
                roundBg(0xFFFDF9F0, 7, line, 1));
        return states;
    }

    private void harvestActiveMatrix() {
        String[][] values = active == 'A' ? valuesA : valuesB;
        for (int i = 0; i < activeRows(); i++) {
            for (int j = 0; j < activeCols(); j++) {
                EditText cell = cells[i][j];
                if (cell == null) {
                    continue;
                }
                String text = cell.getText().toString().trim();
                values[i][j] = text.isEmpty() ? null : text;
            }
        }
    }

    private void setActiveMatrix(char matrix) {
        if (active == matrix) {
            return;
        }
        harvestActiveMatrix();
        active = matrix;
        rebuildGrid();
        updateTabs();
        updateDimensionUi();
    }

    private void changeDimension(boolean forRows, int delta) {
        harvestActiveMatrix();
        if (active == 'A') {
            if (forRows) {
                rowsA = clamp(rowsA + delta);
            } else {
                colsA = clamp(colsA + delta);
            }
        } else {
            if (forRows) {
                rowsB = clamp(rowsB + delta);
            } else {
                colsB = clamp(colsB + delta);
            }
        }
        rebuildGrid();
        updateTabs();
        updateDimensionUi();
    }

    private int clamp(int value) {
        return Math.max(MIN_DIM, Math.min(MAX_DIM, value));
    }

    private void updateTabs() {
        tabAView.setText("A · " + rowsA + "×" + colsA);
        tabBView.setText("B · " + rowsB + "×" + colsB);
        applyTabStyle(tabAView, active == 'A', coral);
        applyTabStyle(tabBView, active == 'B', blue);
    }

    private void applyTabStyle(TextView tab, boolean selected, int color) {
        if (selected) {
            tab.setTextColor(surface);
            tab.setBackground(rippleBg(color, 10, color, 1, withAlpha(0xFFFFFF, 55)));
        } else {
            tab.setTextColor(ink);
            tab.setBackground(rippleBg(surfaceWarm, 10, line, 1, withAlpha(ink, 30)));
        }
    }

    private void updateDimensionUi() {
        int rows = activeRows();
        int cols = activeCols();
        rowsValueView.setText(String.valueOf(rows));
        colsValueView.setText(String.valueOf(cols));

        boolean canRemoveRow = rows > MIN_DIM;
        boolean canAddRow = rows < MAX_DIM;
        boolean canRemoveCol = cols > MIN_DIM;
        boolean canAddCol = cols < MAX_DIM;

        rowsMinusView.setEnabled(canRemoveRow);
        rowsMinusView.setAlpha(canRemoveRow ? 1f : 0.3f);
        rowsPlusView.setEnabled(canAddRow);
        rowsPlusView.setAlpha(canAddRow ? 1f : 0.3f);
        colsMinusView.setEnabled(canRemoveCol);
        colsMinusView.setAlpha(canRemoveCol ? 1f : 0.3f);
        colsPlusView.setEnabled(canAddCol);
        colsPlusView.setAlpha(canAddCol ? 1f : 0.3f);
    }

    private void loadExample() {
        harvestActiveMatrix();
        rowsA = 3;
        colsA = 3;
        rowsB = 3;
        colsB = 3;
        clearValues(valuesA);
        clearValues(valuesB);
        double[][] exampleA = {
                {2, -1, 3},
                {0, 4, 1},
                {5, 2, -2}
        };
        double[][] exampleB = {
                {1, 0, 2},
                {3, 1, 0},
                {0, 2, 4}
        };
        fillValues(valuesA, exampleA);
        fillValues(valuesB, exampleB);
        rebuildGrid();
        updateTabs();
        updateDimensionUi();
    }

    private void clearActiveMatrix() {
        clearValues(active == 'A' ? valuesA : valuesB);
        for (int i = 0; i < activeRows(); i++) {
            for (int j = 0; j < activeCols(); j++) {
                if (cells[i][j] != null) {
                    cells[i][j].setText("");
                }
            }
        }
    }

    private void clearValues(String[][] values) {
        for (int i = 0; i < MAX_DIM; i++) {
            for (int j = 0; j < MAX_DIM; j++) {
                values[i][j] = null;
            }
        }
    }

    private void fillValues(String[][] target, double[][] source) {
        for (int i = 0; i < source.length; i++) {
            for (int j = 0; j < source[i].length; j++) {
                target[i][j] = MatrixEngine.num(source[i][j]).replace('−', '-');
            }
        }
    }

    private String valueAt(char matrix, int row, int col) {
        return (matrix == 'A' ? valuesA : valuesB)[row][col];
    }

    private int activeRows() {
        return active == 'A' ? rowsA : rowsB;
    }

    private int activeCols() {
        return active == 'A' ? colsA : colsB;
    }

    private int activeAccent() {
        return active == 'A' ? coral : blue;
    }

    // ---------------------------------------------------------------------
    // Operations
    // ---------------------------------------------------------------------

    private void runOperation(String operation) {
        harvestActiveMatrix();
        hideKeyboard();

        boolean binary = operation.equals("add")
                || operation.equals("sub")
                || operation.equals("mul");

        Report report;
        try {
            double[][] a = parseMatrix('A', rowsA, colsA);
            double[][] b = binary ? parseMatrix('B', rowsB, colsB) : null;
            switch (operation) {
                case "det":
                    report = MatrixEngine.determinant(a);
                    break;
                case "inv":
                    report = MatrixEngine.inverse(a);
                    break;
                case "trans":
                    report = MatrixEngine.transposeReport(a);
                    break;
                case "rank":
                    report = MatrixEngine.rank(a);
                    break;
                case "trace":
                    report = MatrixEngine.trace(a);
                    break;
                case "add":
                    report = MatrixEngine.addOrSubtract(a, b, false);
                    break;
                case "sub":
                    report = MatrixEngine.addOrSubtract(a, b, true);
                    break;
                case "mul":
                    report = MatrixEngine.multiplyReport(a, b);
                    break;
                default:
                    return;
            }
        } catch (IllegalArgumentException error) {
            report = inputError(error.getMessage());
        }

        renderReport(report);
        pageScroll.postDelayed(this::scrollToTerminal, 140);
    }

    private double[][] parseMatrix(char matrix, int rows, int cols) {
        String[][] values = matrix == 'A' ? valuesA : valuesB;
        double[][] result = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                String raw = values[i][j];
                if (raw == null || raw.trim().isEmpty()) {
                    result[i][j] = 0;
                    continue;
                }
                String text = raw.trim().replace(',', '.').replace('−', '-');
                try {
                    double value = Double.parseDouble(text);
                    if (!Double.isFinite(value)) {
                        throw new NumberFormatException();
                    }
                    result[i][j] = value;
                } catch (NumberFormatException error) {
                    throw new IllegalArgumentException("Sel " + matrix + (i + 1) + (j + 1)
                            + " bukan angka: \"" + raw.trim() + "\".");
                }
            }
        }
        return result;
    }

    private Report inputError(String message) {
        Report report = new Report();
        report.title("INPUT BELUM VALID");
        report.meta("periksa kembali sel matriks");
        report.blank();
        report.error(message == null ? "Ada sel yang tidak dapat dibaca." : message);
        report.blank();
        report.note("Gunakan angka biasa, titik untuk desimal, dan minus untuk negatif.");
        report.math("contoh: 2   -1.5   0.75   4");
        return report;
    }

    private void scrollToTerminal() {
        if (pageScroll == null || terminalCard == null) {
            return;
        }
        int y = Math.max(0, terminalCard.getTop() - dp(8));
        pageScroll.smoothScrollTo(0, y);
        if (terminalScroll != null) {
            terminalScroll.smoothScrollTo(0, 0);
        }
    }

    private void copyTerminal() {
        if (terminalView == null) {
            return;
        }
        ClipboardManager clipboard =
                (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Matrium",
                    terminalView.getText().toString()));
            Toast.makeText(this, "Terminal disalin", Toast.LENGTH_SHORT).show();
        }
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) {
            return;
        }
        InputMethodManager keyboard = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (keyboard != null) {
            keyboard.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
        focus.clearFocus();
    }

    // ---------------------------------------------------------------------
    // Terminal rendering
    // ---------------------------------------------------------------------

    private void renderInitialTerminal() {
        Report report = new Report();
        report.title("MATRIUM // SIAP");
        report.meta("matriks kosong · solver siap");
        report.blank();
        report.section("MULAI");
        report.math("1. pilih tab A atau B");
        report.math("2. atur baris & kolom (maks 6×6)");
        report.math("3. isi sel — sel kosong berarti 0");
        report.math("4. tekan operasi di kartu Operasi");
        report.blank();
        report.section("CATATAN");
        report.note("Desimal pakai titik, contoh 2.5 atau -1.75.");
        report.note("Setiap operasi mencetak rumus, langkah, dan hasil.");
        report.blank();
        report.ok("matrium ~ $ siap menerima soal_");
        renderReport(report);
    }

    private void renderReport(Report report) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        for (Report.Line line : report.lines()) {
            int start = out.length();
            String text = line.text();
            out.append(text);
            int end = out.length();
            applyStyle(out, start, end, line.style());
            out.append('\n');
        }
        terminalView.setText(out);
        if (terminalScroll != null) {
            terminalScroll.post(() -> terminalScroll.scrollTo(0, 0));
        }
    }

    private void applyStyle(SpannableStringBuilder out, int start, int end,
                            Report.Style style) {
        if (end <= start) {
            out.setSpan(new AbsoluteSizeSpan(6, true), start, end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return;
        }
        int flags = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;
        switch (style) {
            case TITLE:
                out.setSpan(new ForegroundColorSpan(terminalWarm), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(15, true), start, end, flags);
                out.setSpan(new StyleSpan(Typeface.BOLD), start, end, flags);
                out.setSpan(new TypefaceSpan(FONT_BLACK), start, end, flags);
                break;
            case META:
                out.setSpan(new ForegroundColorSpan(terminalMuted), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(10, true), start, end, flags);
                break;
            case SECTION:
                out.setSpan(new ForegroundColorSpan(terminalAccent), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(11, true), start, end, flags);
                out.setSpan(new StyleSpan(Typeface.BOLD), start, end, flags);
                out.setSpan(new TypefaceSpan(FONT_MEDIUM), start, end, flags);
                break;
            case MATH:
                out.setSpan(new ForegroundColorSpan(terminalTextColor), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(11, true), start, end, flags);
                break;
            case NOTE:
                out.setSpan(new ForegroundColorSpan(terminalMuted), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(11, true), start, end, flags);
                break;
            case RESULT:
                out.setSpan(new ForegroundColorSpan(terminalWarm), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(13, true), start, end, flags);
                out.setSpan(new StyleSpan(Typeface.BOLD), start, end, flags);
                if (out.toString().substring(start, end).indexOf('[') < 0) {
                    out.setSpan(new BackgroundColorSpan(0xFF2C3945), start, end, flags);
                }
                break;
            case ERROR:
                out.setSpan(new ForegroundColorSpan(terminalRed), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(12, true), start, end, flags);
                out.setSpan(new StyleSpan(Typeface.BOLD), start, end, flags);
                out.setSpan(new BackgroundColorSpan(0xFF382930), start, end, flags);
                break;
            case OK:
                out.setSpan(new ForegroundColorSpan(terminalGreen), start, end, flags);
                out.setSpan(new AbsoluteSizeSpan(11, true), start, end, flags);
                out.setSpan(new StyleSpan(Typeface.BOLD), start, end, flags);
                break;
            case BLANK:
                out.setSpan(new AbsoluteSizeSpan(6, true), start, end, flags);
                break;
            default:
                break;
        }
    }

    // ---------------------------------------------------------------------
    // Drawable helpers
    // ---------------------------------------------------------------------

    private GradientDrawable roundBg(int color, float radiusDp) {
        return roundBg(color, radiusDp, Color.TRANSPARENT, 0);
    }

    private GradientDrawable roundBg(int color, float radiusDp, int strokeColor,
                                     float strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            drawable.setStroke(dp(strokeDp), strokeColor);
        }
        return drawable;
    }

    private Drawable rippleBg(int color, float radiusDp, int strokeColor,
                              float strokeDp, int rippleColor) {
        GradientDrawable content = roundBg(color, radiusDp, strokeColor, strokeDp);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
    }

    private int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
