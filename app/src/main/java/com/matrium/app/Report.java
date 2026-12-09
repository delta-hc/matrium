package com.matrium.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A small, UI-independent transcript of a matrix calculation.
 * The activity renders these lines in the terminal with different styles.
 */
public final class Report {

    public enum Style {
        TITLE,
        META,
        SECTION,
        MATH,
        NOTE,
        RESULT,
        ERROR,
        OK,
        BLANK
    }

    public static final class Line {
        private final Style style;
        private final String text;

        Line(Style style, String text) {
            this.style = style;
            this.text = text;
        }

        public Style style() {
            return style;
        }

        public String text() {
            return text;
        }
    }

    private final List<Line> lines = new ArrayList<>();

    public Report add(Style style, String text) {
        lines.add(new Line(style, text == null ? "" : text));
        return this;
    }

    public Report title(String text) {
        return add(Style.TITLE, text);
    }

    public Report meta(String text) {
        return add(Style.META, text);
    }

    public Report section(String text) {
        return add(Style.SECTION, "▌ " + text);
    }

    public Report math(String text) {
        return add(Style.MATH, text);
    }

    public Report note(String text) {
        return add(Style.NOTE, text);
    }

    public Report result(String text) {
        return add(Style.RESULT, text);
    }

    public Report error(String text) {
        return add(Style.ERROR, text);
    }

    public Report ok(String text) {
        return add(Style.OK, text);
    }

    public Report blank() {
        return add(Style.BLANK, "");
    }

    public List<Line> lines() {
        return Collections.unmodifiableList(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }
}
