package dev.lobster;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class MenuScreen extends LobsterScreen {
    private static final int W = 220;
    private static final int ROW = 20;
    private static final String[] TABS = {"HUD", "Visuale", "Utilità"};
    private static int tab;
    private final Screen parent;

    public MenuScreen() {
        this(null);
    }

    public MenuScreen(Screen parent) {
        super("Lobster Client");
        this.parent = parent;
    }

    private static int tabOf(Module m) {
        return switch (m) {
            case WATERMARK, FPS, PING, COORDS, KEYSTROKES, ARMOR, EFFECTS -> 0;
            case FULLBRIGHT, CHATBG, OUTLINE, FREELOOK -> 1;
            default -> 2;
        };
    }

    private List<Module> shown() {
        List<Module> list = new ArrayList<>();
        for (Module m : Module.values()) if (tabOf(m) == tab) list.add(m);
        return list;
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - 244) / 2; }

    @Override
    protected void init() {
        buttons.clear();
        int x = left();
        int y = top();
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            button(TABS[i], x + i * 74, y + 26, 72, () -> tab = index);
        }
        button("Sposta HUD", x, y + 198, 108, () -> minecraft.gui.setScreen(new HudEditorScreen()));
        button("Coordinate", x + 112, y + 198, 108, () -> minecraft.gui.setScreen(new WaypointScreen()));
        button("Colori", x, y + 220, 108, () -> minecraft.gui.setScreen(new ColorScreen(this)));
        button("Tasti", x + 112, y + 220, 108, () -> minecraft.gui.setScreen(new KeysScreen(this)));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, minecraft.level != null);
        int x = left();
        int y = top();
        title(g, "LOBSTER CLIENT", y, 2.0F);
        drawButtons(g);
        g.fill(x + tab * 74, y + 44, x + tab * 74 + 72, y + 46, Theme.ACCENT);

        int rowY = y + 52;
        for (Module m : shown()) {
            boolean hover = mouseX() >= x && mouseX() < x + W && mouseY() >= rowY && mouseY() < rowY + ROW - 2;
            g.fill(x, rowY, x + W, rowY + ROW - 2, hover ? Theme.HOVER : Theme.ROW);
            g.text(font, m.label, x + 8, rowY + 5, Theme.WHITE, false);
            int sx = x + W - 30;
            g.fill(sx, rowY + 4, sx + 24, rowY + 14, m.enabled ? Theme.ACCENT : Theme.GRAY);
            int knob = m.enabled ? sx + 15 : sx + 1;
            g.fill(knob, rowY + 5, knob + 8, rowY + 13, Theme.WHITE);
            rowY += ROW;
        }
        if (tab == 2) {
            g.fill(x, rowY, x + W, rowY + ROW - 2, Theme.ROW);
            g.text(font, "Volo creativa (clicca)", x + 8, rowY + 5, Theme.WHITE, false);
            String value = Config.flyBoost == 1.0F ? "Normale" : Config.flyBoost + "x";
            g.text(font, value, x + W - 8 - font.width(value), rowY + 5, Theme.ACCENT, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double my = event.y() - top() - 52;
        List<Module> list = shown();
        if (event.x() >= left() && event.x() < left() + W && my >= 0 && (int) my / ROW < list.size()) {
            Module m = list.get((int) my / ROW);
            m.enabled = !m.enabled;
            Config.save();
            return true;
        }
        if (tab == 2 && event.x() >= left() && event.x() < left() + W && my >= 0 && (int) my / ROW == list.size()) {
            float f = Config.flyBoost;
            Config.flyBoost = f < 1.5F ? 1.5F : f < 2.0F ? 2.0F : f < 4.0F ? 4.0F : 1.0F;
            Config.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
