package dev.onyx;

/** Colori ARGB. Accento e sfondo si cambiano dal menu "Colori". */
public final class Theme {
    public static int ACCENT = 0xFF2F7BFF;
    public static int BLACK = 0xFF0A0C12;
    public static int PANEL = 0xB00A0C12;
    public static int HOVER = 0xFF151B2B;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFF6B7280;
    public static final int RED = 0xFFFF5555;

    public static void setBackground(int rgb) {
        BLACK = 0xFF000000 | rgb;
        PANEL = 0xB0000000 | rgb;
    }

    public static int alpha(int color, int a) {
        return (a << 24) | (color & 0xFFFFFF);
    }

    /** Versione scurita dell'accento, per le sfumature. */
    public static int dark() {
        return 0xFF000000 | ((ACCENT >> 2) & 0x3F3F3F);
    }
}
