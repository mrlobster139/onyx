package dev.lobster;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;

/** Contorno giallo sui cosciotti, in base alla saturazione (come AppleSkin). */
public final class Saturation {
    // '#' contorno, 'o' interno del cosciotto
    private static final String[] SHAPE = {
        "...####..",
        "..#oooo#.",
        ".#oooooo#",
        ".#oooooo#",
        ".#oooooo#",
        "..#oooo#.",
        ".#o####..",
        "#oo#.....",
        ".##......"
    };

    public static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (!Module.SATURATION.enabled || mc.player == null) return;
        if (mc.player.isCreative() || mc.player.isSpectator()
                || mc.player.getVehicle() instanceof LivingEntity) return;
        float saturation = mc.player.getFoodData().getSaturationLevel();
        int right = g.guiWidth() / 2 + 91;
        int y = g.guiHeight() - 39;
        for (int i = 0; i < 10; i++) {
            float amount = saturation - i * 2;
            if (amount <= 0) break;
            int x = right - i * 8 - 9;
            // la barra si riempie da destra: con poca saturazione solo la meta' destra
            int from = amount >= 1.5F ? 0 : amount >= 0.5F ? 4 : 6;
            for (int row = 0; row < 9; row++) {
                for (int col = from; col < 9; col++) {
                    char pixel = SHAPE[row].charAt(col);
                    if (pixel == '.') continue;
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, pixel == '#' ? 0xFFFFD83D : 0x55FFD83D);
                }
            }
        }
    }
}
