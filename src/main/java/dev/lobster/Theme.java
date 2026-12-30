package dev.lobster;

/** Tutti i colori derivano da due scelte: accento e sfondo. */
public final class Theme {
    public static int ACCENT = 0xFF2F7BFF;
    public static int BLACK = 0xFF0A0C12;
    public static int PANEL = 0xB00A0C12;
    public static int HOVER = 0xFF151B2B;
    public static int ROW = 0xFF10131C;
    public static int BORDER = 0xFF2A3350;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFF6B7280;
    public static final int RED = 0xFFFF5555;

    /** Imposta lo sfondo e ricalcola le tonalità vicine. */
    public static void setBackground(int rgb) {
        BLACK = 0xFF000000 | rgb;
        PANEL = 0xB0000000 | rgb;
        HOVER = 0xFF000000 | mix(rgb, 0xFFFFFF, 0.10F);
        ROW = 0xFF000000 | mix(rgb, 0xFFFFFF, 0.05F);
        BORDER = 0xFF000000 | mix(rgb, 0xFFFFFF, 0.20F);
    }

    public static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return (r << 16) | (g << 8) | bl;
    }

    public static int alpha(int color, int a) {
        return (a << 24) | (color & 0xFFFFFF);
    }

    /** Fondo delle schermate: sfondo scelto, appena schiarito dall'accento. */
    public static int tint() {
        return 0xFF000000 | mix(BLACK & 0xFFFFFF, ACCENT & 0xFFFFFF, 0.22F);
    }
}
