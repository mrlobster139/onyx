package dev.onyx;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final int W = 200;
    private static final int ROW = 22;

    public MenuScreen() {
        super(Component.literal("Onyx Client"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - (30 + Module.values().length * ROW + 6)) / 2; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = left();
        int y = top();
        double mx = minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
        double my = minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());

        g.fill(x, y, x + W, y + 36 + Module.values().length * ROW, Theme.BLACK);
        g.fill(x, y, x + W, y + 2, Theme.BLUE);
        g.centeredText(font, "ONYX CLIENT", width / 2, y + 12, Theme.BLUE);

        int rowY = y + 30;
        for (Module m : Module.values()) {
            if (mx >= x && mx < x + W && my >= rowY && my < rowY + ROW) {
                g.fill(x, rowY, x + W, rowY + ROW, Theme.HOVER);
            }
            g.text(font, m.label, x + 12, rowY + 7, Theme.WHITE, false);
            // interruttore
            int sx = x + W - 36;
            g.fill(sx, rowY + 6, sx + 24, rowY + 16, m.enabled ? Theme.BLUE : Theme.GRAY);
            int knob = m.enabled ? sx + 15 : sx + 1;
            g.fill(knob, rowY + 7, knob + 8, rowY + 15, Theme.WHITE);
            rowY += ROW;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = (int) Math.floor((event.y() - top() - 30) / ROW);
        if (event.x() >= left() && event.x() < left() + W && index >= 0 && index < Module.values().length) {
            Module m = Module.values()[index];
            m.enabled = !m.enabled;
            Config.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
