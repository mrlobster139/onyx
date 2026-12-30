package dev.lobster;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

/** Trascina i riquadri per spostare l'HUD. Tasto destro = posizione predefinita. */
public class HudEditorScreen extends LobsterScreen {
    private Hud.Element dragging;
    private double offsetX, offsetY;

    public HudEditorScreen() {
        super("Sposta HUD");
    }

    @Override
    protected void init() {
        buttons.clear();
        Hud.Element[] all = Hud.Element.values();
        for (int i = 0; i < all.length; i++) {
            Hud.Element e = all[i];
            button("Sfondo " + e.label, width / 2 - 202 + i * 102, height / 2 + 14, 98, () -> {
                e.background = !e.background;
                Config.save();
            });
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        g.centeredText(font, "Trascina: sposta. Rotella: dimensione. Destro: ripristina",
                width / 2, height / 2 - 4, Theme.WHITE);
        drawButtons(g);
        for (Hud.Element e : Hud.Element.values()) {
            int index = e.ordinal();
            g.centeredText(font, e.background ? "Attivo" : "Spento", width / 2 - 153 + index * 102,
                    height / 2 + 36, e.background ? Theme.ACCENT : Theme.GRAY);
        }
        for (Hud.Element e : Hud.Element.values()) {
            int x = e.left(width);
            int y = e.top(height);
            g.fill(x, y, x + e.width(), y + e.height(), Theme.alpha(Theme.ACCENT, 0x40));
            g.fill(x, y, x + e.width(), y + 1, Theme.ACCENT);
            g.text(font, e.label + " " + Math.round(e.scale * 100) + "%", x + 3, y + e.height() - 10, Theme.WHITE, true);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Hud.Element e : Hud.Element.values()) {
            int x = e.left(width);
            int y = e.top(height);
            if (event.x() < x || event.x() >= x + e.width() || event.y() < y || event.y() >= y + e.height()) continue;
            if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
                e.x = -1;
                e.y = -1;
                e.scale = 1.0F;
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
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (Hud.Element e : Hud.Element.values()) {
            int x = e.left(width);
            int y = e.top(height);
            if (mouseX < x || mouseX >= x + e.width() || mouseY < y || mouseY >= y + e.height()) continue;
            e.scale = Math.max(0.5F, Math.min(2.0F, e.scale + (scrollY > 0 ? 0.1F : -0.1F)));
            Config.save();
            return true;
        }
        return false;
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
