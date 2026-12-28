package dev.onyx;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int COL = 160;
    private static final int ROW = 22;

    public MenuScreen() {
        super(Component.literal("Onyx Client"));
    }

    private int rows() { return (Module.values().length + 1) / 2; }
    private int panelHeight() { return 30 + rows() * ROW + 32; }
    private int left() { return (width - COL * 2) / 2; }
    private int top() { return (height - panelHeight()) / 2; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = left();
        int y = top();
        double mx = minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
        double my = minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());

        g.fill(x, y, x + COL * 2, y + panelHeight(), Theme.BLACK);
        g.fill(x, y, x + COL * 2, y + 2, Theme.BLUE);
        g.centeredText(font, "ONYX CLIENT", width / 2, y + 12, Theme.BLUE);

        Module[] modules = Module.values();
        for (int i = 0; i < modules.length; i++) {
            int cx = x + (i % 2) * COL;
            int cy = y + 30 + (i / 2) * ROW;
            if (mx >= cx && mx < cx + COL && my >= cy && my < cy + ROW) {
                g.fill(cx, cy, cx + COL, cy + ROW, Theme.HOVER);
            }
            g.text(font, modules[i].label, cx + 10, cy + 7, Theme.WHITE, false);
            int sx = cx + COL - 32;
            g.fill(sx, cy + 6, sx + 24, cy + 16, modules[i].enabled ? Theme.BLUE : Theme.GRAY);
            int knob = modules[i].enabled ? sx + 15 : sx + 1;
            g.fill(knob, cy + 7, knob + 8, cy + 15, Theme.WHITE);
        }

        int by = y + 36 + rows() * ROW;
        button(g, "Sposta HUD", x + 8, by, mx, my);
        button(g, "Coordinate salvate", x + COL + 8, by, mx, my);
    }

    private void button(GuiGraphicsExtractor g, String text, int x, int y, double mx, double my) {
        boolean hover = mx >= x && mx < x + COL - 16 && my >= y && my < y + 20;
        g.fill(x, y, x + COL - 16, y + 20, hover ? Theme.BLUE : Theme.HOVER);
        g.centeredText(font, text, x + (COL - 16) / 2, y + 6, Theme.WHITE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() - left();
        double my = event.y() - top() - 30;
        if (mx >= 0 && mx < COL * 2 && my >= 0) {
            int column = (int) mx / COL;
            int index = (int) my / ROW * 2 + column;
            if (my < rows() * ROW && index < Module.values().length) {
                Module m = Module.values()[index];
                m.enabled = !m.enabled;
                Config.save();
                return true;
            }
            if (my >= rows() * ROW + 6 && my < rows() * ROW + 26) {
                minecraft.gui.setScreen(column == 0 ? new HudEditorScreen() : new WaypointScreen());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
