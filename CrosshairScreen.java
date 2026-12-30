package dev.lobster;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class CrosshairScreen extends LobsterScreen {
    private final Screen parent;

    public CrosshairScreen(Screen parent) {
        super("Mirino");
        this.parent = parent;
    }

    private int left() { return width / 2 - 100; }
    private int top() { return height / 2 - 90; }

    @Override
    protected void init() {
        buttons.clear();
        int x = left();
        int y = top();
        for (int i = 0; i < Crosshair.SHAPES.length; i++) {
            int index = i;
            button(Crosshair.SHAPES[i], x + i * 51, y + 24, 49, () -> { Crosshair.shape = index; Config.save(); });
        }
        button("-", x + 50, y + 50, 20, () -> { Crosshair.size = Math.max(1, Crosshair.size - 1); Config.save(); });
        button("+", x + 130, y + 50, 20, () -> { Crosshair.size = Math.min(12, Crosshair.size + 1); Config.save(); });
        button("Attiva / disattiva", x + 40, y + 150, 120, () -> {
            Module.CROSSHAIR.enabled = !Module.CROSSHAIR.enabled;
            Config.save();
        });
        button("Indietro", x + 50, y + 172, 100, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, minecraft.level != null);
        int x = left();
        int y = top();
        title(g, "MIRINO", y - 8, 2.0F);
        drawButtons(g);
        g.fill(x + Crosshair.shape * 51, y + 43, x + Crosshair.shape * 51 + 49, y + 45, Theme.ACCENT);
        g.centeredText(font, "Misura " + Crosshair.size, width / 2, y + 55, Theme.WHITE);
        for (int i = 0; i < Crosshair.COLORS.length; i++) {
            g.fill(x + i * 25, y + 76, x + i * 25 + 20, y + 96,
                    Crosshair.color == Crosshair.COLORS[i] ? Theme.ACCENT : Theme.GRAY);
            g.fill(x + i * 25 + 2, y + 78, x + i * 25 + 18, y + 94, 0xFF000000 | Crosshair.COLORS[i]);
        }
        g.fill(width / 2 - 20, y + 104, width / 2 + 20, y + 144, 0xFF55606E);
        Crosshair.draw(g, width / 2, y + 124);
        g.centeredText(font, Module.CROSSHAIR.enabled ? "Attivo" : "Spento", width / 2 + 60, y + 120,
                Module.CROSSHAIR.enabled ? Theme.ACCENT : Theme.GRAY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() - left();
        double my = event.y() - top();
        if (mx >= 0 && my >= 76 && my < 96 && (int) mx / 25 < Crosshair.COLORS.length) {
            Crosshair.color = Crosshair.COLORS[(int) mx / 25];
            Config.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
