package dev.lobster;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Crosshair {
    public static final String[] SHAPES = {"Croce", "Punto", "Cerchio", "Quadrato"};
    public static final int[] COLORS = {0xFFFFFF, 0x2F7BFF, 0x22D3EE, 0x22C55E, 0xEC4899, 0xEF4444, 0xEAB308, 0x000000};
    public static int shape = 0;
    public static int size = 4;
    public static int color = 0xFFFFFF;

    public static void draw(GuiGraphicsExtractor g, int x, int y) {
        int c = 0xFF000000 | color;
        switch (shape) {
            case 1 -> {
                int r = Math.max(1, size / 2);
                g.fill(x - r, y - r, x + r, y + r, c);
            }
            case 2 -> {
                for (int a = 0; a < 360; a += 5) {
                    int px = x + (int) Math.round(Math.cos(Math.toRadians(a)) * size);
                    int py = y + (int) Math.round(Math.sin(Math.toRadians(a)) * size);
                    g.fill(px, py, px + 1, py + 1, c);
                }
            }
            case 3 -> {
                g.fill(x - size, y - size, x + size + 1, y - size + 1, c);
                g.fill(x - size, y + size, x + size + 1, y + size + 1, c);
                g.fill(x - size, y - size, x - size + 1, y + size + 1, c);
                g.fill(x + size, y - size, x + size + 1, y + size + 1, c);
            }
            default -> {
                g.fill(x - size, y, x + size + 1, y + 1, c);
                g.fill(x, y - size, x + 1, y + size + 1, c);
            }
        }
    }

    public static void hud(GuiGraphicsExtractor g) {
        if (!Minecraft.getInstance().options.getCameraType().isFirstPerson()) return;
        draw(g, g.guiWidth() / 2, g.guiHeight() / 2);
    }
}
