package dev.onyx;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Trascina i riquadri per spostare l'HUD. Tasto destro = posizione predefinita. */
public class HudEditorScreen extends Screen {
    private Hud.Element dragging;
    private double offsetX, offsetY;

    public HudEditorScreen() {
        super(Component.literal("Sposta HUD"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        g.centeredText(font, "Trascina i riquadri. Tasto destro: ripristina. Esc: chiudi",
                width / 2, height / 2 - 4, Theme.WHITE);
        for (Hud.Element e : Hud.Element.values()) {
            int x = e.left(width);
            int y = e.top(height);
            g.fill(x, y, x + e.w, y + e.h, 0x402F7BFF);
            g.fill(x, y, x + e.w, y + 1, Theme.BLUE);
            g.text(font, e.label, x + 3, y + e.h - 10, Theme.WHITE, true);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Hud.Element e : Hud.Element.values()) {
            int x = e.left(width);
            int y = e.top(height);
            if (event.x() < x || event.x() >= x + e.w || event.y() < y || event.y() >= y + e.h) continue;
            if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                e.x = -1;
                e.y = -1;
                Config.save();
            } else {
                dragging = e;
                offsetX = event.x() - x;
                offsetY = event.y() - y;
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging == null) return false;
        dragging.x = Math.max(0, (int) (event.x() - offsetX));
        dragging.y = Math.max(0, (int) (event.y() - offsetY));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragging != null) Config.save();
        dragging = null;
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
