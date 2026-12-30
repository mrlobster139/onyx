package dev.lobster;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class ColorScreen extends LobsterScreen {
    private static final int[] ACCENTS = {0x2F7BFF, 0x22D3EE, 0x22C55E, 0xA855F7, 0xEC4899, 0xEF4444, 0xF97316, 0xEAB308};
    private static final int[] BACKGROUNDS = {0x0A0C12, 0x000000, 0x1A1D24, 0x0B1230, 0x170B26};
    private static final String[] CHANNELS = {"R", "G", "B"};
    private final Screen parent;

    public ColorScreen(Screen parent) {
        super("Colori");
        this.parent = parent;
    }

    private int left() { return width / 2 - 100; }
    private int top() { return height / 2 - 90; }

    @Override
    protected void init() {
        buttons.clear();
        button("Indietro", width / 2 - 50, top() + 170, 100, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, minecraft.level != null);
        int x = left();
        int y = top();
        title(g, "COLORI", y - 12, 2.0F);
        g.text(font, "Colore principale", x, y + 14, Theme.WHITE, false);
        for (int i = 0; i < ACCENTS.length; i++) {
            swatch(g, x + i * 25, y + 26, ACCENTS[i], (Theme.ACCENT & 0xFFFFFF) == ACCENTS[i]);
        }
        g.text(font, "Oppure regolalo a mano", x, y + 52, Theme.GRAY, false);
        for (int i = 0; i < 3; i++) {
            int rowY = y + 66 + i * 16;
            int value = (Theme.ACCENT >> (16 - i * 8)) & 0xFF;
            g.text(font, CHANNELS[i], x, rowY + 1, Theme.WHITE, false);
            g.fill(x + 14, rowY + 3, x + 174, rowY + 7, Theme.GRAY);
            g.fill(x + 14, rowY + 3, x + 14 + value * 160 / 255, rowY + 7, Theme.ACCENT);
            g.text(font, String.valueOf(value), x + 180, rowY + 1, Theme.WHITE, false);
        }
        g.text(font, "Sfondo", x, y + 120, Theme.WHITE, false);
        for (int i = 0; i < BACKGROUNDS.length; i++) {
            swatch(g, x + i * 25, y + 132, BACKGROUNDS[i], (Theme.BLACK & 0xFFFFFF) == BACKGROUNDS[i]);
        }
        drawButtons(g);
    }

    private void swatch(GuiGraphicsExtractor g, int x, int y, int rgb, boolean selected) {
        g.fill(x, y, x + 20, y + 20, selected ? Theme.WHITE : Theme.GRAY);
        g.fill(x + 2, y + 2, x + 18, y + 18, 0xFF000000 | rgb);
    }

    private boolean slide(double mx, double my) {
        int row = (int) Math.floor((my - top() - 66) / 16);
        if (row < 0 || row > 2 || mx < left() + 10 || mx > left() + 178) return false;
        int value = (int) Math.max(0, Math.min(255, (mx - left() - 14) * 255 / 160));
        int shift = 16 - row * 8;
        Theme.ACCENT = (Theme.ACCENT & ~(0xFF << shift)) | (value << shift);
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() - left();
        double my = event.y() - top();
        if (mx >= 0 && my >= 26 && my < 46 && (int) mx / 25 < ACCENTS.length) {
            Theme.ACCENT = 0xFF000000 | ACCENTS[(int) mx / 25];
            Config.save();
            return true;
        }
        if (mx >= 0 && my >= 132 && my < 152 && (int) mx / 25 < BACKGROUNDS.length) {
            Theme.setBackground(BACKGROUNDS[(int) mx / 25]);
            Config.save();
            return true;
        }
        if (slide(event.x(), event.y())) return true;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return slide(event.x(), event.y());
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        Config.save();
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
