package dev.onyx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Base comune dei menu Onyx: sfondo stellato, titolo e pulsanti. */
public abstract class OnyxScreen extends Screen {
    protected record Btn(String label, int x, int y, int w, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + 18;
        }
    }

    protected final List<Btn> buttons = new ArrayList<>();

    protected OnyxScreen(String title) {
        super(Component.literal(title));
    }

    protected void button(String label, int x, int y, int w, Runnable action) {
        buttons.add(new Btn(label, x, y, w, action));
    }

    protected double mouseX() { return minecraft.mouseHandler.getScaledXPos(minecraft.getWindow()); }
    protected double mouseY() { return minecraft.mouseHandler.getScaledYPos(minecraft.getWindow()); }

    protected void background(GuiGraphicsExtractor g, boolean inWorld) {
        g.fillGradient(0, 0, width, height,
                inWorld ? 0xC005060A : 0xFF05060A, inWorld ? Theme.alpha(Theme.dark(), 0xD0) : Theme.dark());
        long t = System.currentTimeMillis();
        for (int i = 0; i < 90; i++) {
            // posizioni fisse pseudo-casuali, con un leggero movimento
            int x = (int) (((i * 7919L) % 1000) * width / 1000);
            int y = (int) ((((i * 4801L) % 1000) * height / 1000 + t / 250) % Math.max(1, height));
            g.fill(x, y, x + 1, y + 1, i % 5 == 0 ? Theme.alpha(Theme.ACCENT, 0xC0) : 0x70FFFFFF);
        }
    }

    protected void title(GuiGraphicsExtractor g, String text, int y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(width / 2.0F, (float) y);
        g.pose().scale(scale, scale);
        g.centeredText(font, text, 1, 1, Theme.ACCENT);
        g.centeredText(font, text, 0, 0, Theme.WHITE);
        g.pose().popMatrix();
    }

    protected void drawButtons(GuiGraphicsExtractor g) {
        double mx = mouseX();
        double my = mouseY();
        for (Btn b : buttons) {
            boolean hover = b.contains(mx, my);
            g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + 18, hover ? Theme.ACCENT : 0xFF2A3350);
            g.fill(b.x() + 1, b.y() + 1, b.x() + b.w() - 1, b.y() + 17, hover ? Theme.HOVER : 0xFF10131C);
            g.centeredText(font, b.label(), b.x() + b.w() / 2, b.y() + 5, Theme.WHITE);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (Btn b : List.copyOf(buttons)) {
            if (b.contains(event.x(), event.y())) {
                b.action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
