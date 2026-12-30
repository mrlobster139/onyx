package dev.lobster;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class Hud {
    /** Gruppi spostabili. x e y a -1 indicano la posizione predefinita. */
    public enum Element {
        INFO("Info", 110, 58),
        KEYS("Tasti", 64, 86),
        ARMOR("Armatura", 52, 86),
        EFFECTS("Effetti", 130, 60);

        public final String label;
        public final int w, h;
        public int x = -1, y = -1;
        public float scale = 1.0F;
        public boolean background = true;

        public int width() { return Math.round(w * scale); }
        public int height() { return Math.round(h * scale); }

        Element(String label, int w, int h) {
            this.label = label;
            this.w = w;
            this.h = h;
        }

        public int left(int screenWidth) {
            int def = switch (this) {
                case INFO, KEYS -> 5;
                case ARMOR, EFFECTS -> screenWidth - width() - 5;
            };
            return Math.max(0, Math.min(x < 0 ? def : x, screenWidth - width()));
        }

        public int top(int screenHeight) {
            int def = switch (this) {
                case INFO, EFFECTS -> 5;
                case KEYS -> 68;
                case ARMOR -> screenHeight / 2 - height() / 2;
            };
            return Math.max(0, Math.min(y < 0 ? def : y, screenHeight - height()));
        }
    }

    private static boolean boxes = true;
    private static String message = "";
    private static long messageUntil;

    public static void message(String text) {
        message = text;
        messageUntil = System.currentTimeMillis() + 3000;
    }

    public static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        int sw = g.guiWidth();
        int sh = g.guiHeight();

        scaled(g, Element.INFO, () -> info(g, mc, 0, 0));
        if (Module.KEYSTROKES.enabled || Module.CPS.enabled) scaled(g, Element.KEYS, () -> keys(g, mc, 0, 0));
        if (Module.ARMOR.enabled) scaled(g, Element.ARMOR, () -> armor(g, mc, 0, 0));
        if (Module.EFFECTS.enabled) scaled(g, Element.EFFECTS, () -> effects(g, mc, 0, 0));
        if (Module.DURABILITY.enabled) durability(g, mc, sw, sh);

        if (Module.WAYPOINTS.enabled) Markers.waypoints(g, mc);
        if (Module.USERS.enabled) Markers.users(g, mc);
        notification(g, mc, sw);
    }

    private static void scaled(GuiGraphicsExtractor g, Element e, Runnable content) {
        boxes = e.background;
        g.pose().pushMatrix();
        g.pose().translate((float) e.left(g.guiWidth()), (float) e.top(g.guiHeight()));
        g.pose().scale(e.scale, e.scale);
        content.run();
        g.pose().popMatrix();
        boxes = true;
    }

    /** Pannello blu e nero dietro la chat quando è aperta. */
    public static void chat(GuiGraphicsExtractor g) {
        if (!Module.CHATBG.enabled || !(Minecraft.getInstance().gui.screen() instanceof ChatScreen)) return;
        int bottom = g.guiHeight() - 38;
        g.fill(0, bottom - 184, 332, bottom, Theme.PANEL);
        g.fill(0, bottom - 185, 332, bottom - 184, Theme.ACCENT);
    }

    private static void info(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
        List<String> lines = new ArrayList<>();
        if (Module.WATERMARK.enabled) lines.add("LOBSTER CLIENT");
        if (Module.FPS.enabled) lines.add("FPS  " + mc.getFps());
        if (Module.PING.enabled && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) lines.add("Ping  " + info.getLatency() + " ms");
        }
        if (Module.COORDS.enabled) {
            lines.add("XYZ  " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
        }
        for (String line : lines) {
            box(g, x, y, mc.font.width(line) + 10, 13);
            g.text(mc.font, line, x + 6, y + 3, Theme.WHITE, false);
            y += 15;
        }
    }

    private static void cps(GuiGraphicsExtractor g, Minecraft mc, String text, boolean left, int x, int y) {
        box(g, x, y, 31, 20);
        g.centeredText(mc.font, text, x + 16, y + 2, Theme.ACCENT);
        g.centeredText(mc.font, String.valueOf(Cps.get(left)), x + 16, y + 11, Theme.WHITE);
    }

    private static void keys(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
        if (Module.CPS.enabled) {
            int below = Module.KEYSTROKES.enabled ? y + 66 : y;
            cps(g, mc, "SX", true, x, below);
            cps(g, mc, "DX", false, x + 33, below);
        }
        if (!Module.KEYSTROKES.enabled) return;
        key(g, mc, "W", mc.options.keyUp, x + 22, y, 20);
        key(g, mc, "A", mc.options.keyLeft, x, y + 22, 20);
        key(g, mc, "S", mc.options.keyDown, x + 22, y + 22, 20);
        key(g, mc, "D", mc.options.keyRight, x + 44, y + 22, 20);
        key(g, mc, "SPAZIO", mc.options.keyJump, x, y + 44, 64);
    }

    private static void armor(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
        for (EquipmentSlot slot : new EquipmentSlot[] {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                box(g, x, y, 52, 20);
                g.item(stack, x + 4, y + 2);
                if (stack.isDamageableItem()) {
                    int pct = percent(stack);
                    g.text(mc.font, pct + "%", x + 23, y + 6, pct <= 10 ? Theme.RED : Theme.WHITE, false);
                }
            }
            y += 22;
        }
    }

    private static void effects(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
        for (MobEffectInstance effect : mc.player.getActiveEffects()) {
            if (!effect.showIcon()) continue;
            String name = effect.getEffect().value().getDisplayName().getString();
            if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
            int s = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "∞" : String.format("%d:%02d", s / 60, s % 60);
            String line = name + "  " + time;
            box(g, x, y, Math.max(130, mc.font.width(line) + 10), 13);
            g.text(mc.font, line, x + 6, y + 3, Theme.WHITE, false);
            y += 15;
        }
    }

    private static void durability(GuiGraphicsExtractor g, Minecraft mc, int sw, int sh) {
        int y = sh / 2 + 20;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem() || percent(stack) > 10) continue;
            g.centeredText(mc.font, "! " + stack.getHoverName().getString() + " quasi rotto ("
                    + percent(stack) + "%)", sw / 2, y, Theme.RED);
            y += 11;
        }
    }

    private static int percent(ItemStack stack) {
        return (stack.getMaxDamage() - stack.getDamageValue()) * 100 / stack.getMaxDamage();
    }

    /** Scheda in alto al centro: entra scorrendo, resta, poi esce. */
    private static void notification(GuiGraphicsExtractor g, Minecraft mc, int sw) {
        long left = messageUntil - System.currentTimeMillis();
        if (left <= 0) return;
        float in = Math.min(1.0F, (3000 - left) / 200.0F);
        float out = Math.min(1.0F, left / 300.0F);
        int w = Math.max(mc.font.width(message), mc.font.width("Lobster Client")) + 20;
        int x = (sw - w) / 2;
        int y = Math.round(-32 + 40 * Math.min(in, out));
        g.fill(x, y, x + w, y + 28, Theme.BLACK);
        g.fill(x, y + 26, x + Math.round(w * left / 3000.0F), y + 28, Theme.ACCENT);
        g.centeredText(mc.font, "Lobster Client", sw / 2, y + 4, Theme.ACCENT);
        g.centeredText(mc.font, message, sw / 2, y + 15, Theme.WHITE);
    }

    private static void box(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        if (!boxes) return;
        g.fill(x, y, x + w, y + h, Theme.PANEL);
        g.fill(x, y, x + 2, y + h, Theme.ACCENT);
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, String text, KeyMapping key, int x, int y, int w) {
        if (boxes || key.isDown()) g.fill(x, y, x + w, y + 20, key.isDown() ? Theme.ACCENT : Theme.PANEL);
        g.centeredText(mc.font, text, x + w / 2, y + 6, Theme.WHITE);
    }
}
