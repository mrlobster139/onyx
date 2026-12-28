package dev.onyx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class Hud {
    public static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        List<String> lines = new ArrayList<>();
        if (Module.WATERMARK.enabled) lines.add("ONYX CLIENT");
        if (Module.FPS.enabled) lines.add("FPS  " + mc.getFps());
        if (Module.PING.enabled && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) lines.add("Ping  " + info.getLatency() + " ms");
        }
        if (Module.COORDS.enabled) {
            lines.add("XYZ  " + (int) Math.floor(mc.player.getX()) + " "
                    + (int) Math.floor(mc.player.getY()) + " " + (int) Math.floor(mc.player.getZ()));
        }

        int y = 5;
        for (String line : lines) {
            box(g, 5, y, mc.font.width(line) + 10, 13);
            g.text(mc.font, line, 11, y + 3, Theme.WHITE, false);
            y += 15;
        }

        if (Module.KEYSTROKES.enabled) {
            y += 3;
            key(g, mc, "W", mc.options.keyUp, 27, y, 20);
            key(g, mc, "A", mc.options.keyLeft, 5, y + 22, 20);
            key(g, mc, "S", mc.options.keyDown, 27, y + 22, 20);
            key(g, mc, "D", mc.options.keyRight, 49, y + 22, 20);
            key(g, mc, "SPAZIO", mc.options.keyJump, 5, y + 44, 64);
        }

        if (Module.ARMOR.enabled) {
            int ax = g.guiWidth() - 24;
            int ay = g.guiHeight() / 2 - 36;
            for (EquipmentSlot slot : new EquipmentSlot[] {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    box(g, ax, ay, 20, 20);
                    g.item(stack, ax + 2, ay + 2);
                    g.itemDecorations(mc.font, stack, ax + 2, ay + 2);
                }
                ay += 22;
            }
        }
    }

    private static void box(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, Theme.PANEL);
        g.fill(x, y, x + 2, y + h, Theme.BLUE);
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, String text, KeyMapping key, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, key.isDown() ? Theme.BLUE : Theme.PANEL);
        g.centeredText(mc.font, text, x + w / 2, y + 6, Theme.WHITE);
    }
}
