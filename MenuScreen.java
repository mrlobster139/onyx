package dev.lobster;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class MenuScreen extends LobsterScreen {
    private static final int W = 300;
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
            case WATERMARK, FPS, PING, COORDS, KEYSTROKES, ARMOR, EFFECTS, CPS -> 0;
            case FULLBRIGHT, CHATBG, OUTLINE, FREELOOK, CROSSHAIR -> 1;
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
            button(TABS[i], x + i * 101, y + 26, 98, () -> tab = index);
        }
        button("Sposta HUD", x, y + 160, 148, () -> minecraft.gui.setScreen(new HudEditorScreen()));
        button("Coordinate", x + 152, y + 160, 148, () -> minecraft.gui.setScreen(new WaypointScreen()));
        button("Colori", x, y + 182, 148, () -> minecraft.gui.setScreen(new ColorScreen(this)));
        button("Tasti", x + 152, y + 182, 148, () -> minecraft.gui.setScreen(new KeysScreen(this)));
        button("Mirino", x, y + 204, 148, () -> minecraft.gui.setScreen(new CrosshairScreen(this)));
        button("Profili", x + 152, y + 204, 148, () -> {
            if (Module.PROFILES.enabled) minecraft.gui.setScreen(new ProfilesScreen(this));
            else Hud.message("Profili disattivati");
        });
    }

    /** Posizione della cella i nella griglia a due colonne. */
    private int cellX(int i) { return left() + (i % 2) * 152; }
    private int cellY(int i) { return top() + 52 + (i / 2) * ROW; }

    private boolean inCell(int i, double mx, double my) {
        return mx >= cellX(i) && mx < cellX(i) + 148 && my >= cellY(i) && my < cellY(i) + ROW - 2;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, minecraft.level != null);
        int x = left();
        int y = top();
        title(g, "LOBSTER CLIENT", y, 2.0F);
        drawButtons(g);
        g.fill(x + tab * 101, y + 44, x + tab * 101 + 98, y + 46, Theme.ACCENT);

        List<Module> list = shown();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int cx = cellX(i);
            int cy = cellY(i);
            g.fill(cx, cy, cx + 148, cy + ROW - 2, inCell(i, mouseX(), mouseY()) ? Theme.HOVER : Theme.ROW);
            g.text(font, m.label, cx + 6, cy + 5, Theme.WHITE, false);
            int sx = cx + 120;
            g.fill(sx, cy + 4, sx + 24, cy + 14, m.enabled ? Theme.ACCENT : Theme.GRAY);
            int knob = m.enabled ? sx + 15 : sx + 1;
            g.fill(knob, cy + 5, knob + 8, cy + 13, Theme.WHITE);
        }
        if (tab == 2) {
            int i = list.size();
            g.fill(cellX(i), cellY(i), cellX(i) + 148, cellY(i) + ROW - 2,
                    inCell(i, mouseX(), mouseY()) ? Theme.HOVER : Theme.ROW);
            g.text(font, "Volo creativa", cellX(i) + 6, cellY(i) + 5, Theme.WHITE, false);
            String value = Config.flyBoost == 1.0F ? "No" : Config.flyBoost + "x";
            g.text(font, value, cellX(i) + 142 - font.width(value), cellY(i) + 5, Theme.ACCENT, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        List<Module> list = shown();
        for (int i = 0; i < list.size(); i++) {
            if (inCell(i, event.x(), event.y())) {
                list.get(i).enabled = !list.get(i).enabled;
                Config.save();
                return true;
            }
        }
        if (tab == 2 && inCell(list.size(), event.x(), event.y())) {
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
