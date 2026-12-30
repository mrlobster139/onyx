package dev.lobster;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Elenco dei waypoint: clicca il nome per rinominare, "Si/No" per mostrarlo. */
public class WaypointScreen extends LobsterScreen {
    private static final int W = 280;
    private static final int MAX = 7;
    private Waypoints.Point selected;
    private EditBox nameBox;
    private int scroll;

    public WaypointScreen() {
        super("Waypoint");
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - 200) / 2; }

    @Override
    protected void init() {
        buttons.clear();
        nameBox = new EditBox(font, left() + 60, top() + 180, W - 60, 16, Component.literal("Nome"));
        nameBox.setMaxLength(24);
        if (selected != null) nameBox.setValue(selected.name());
        nameBox.setResponder(text -> {
            if (selected != null && !text.equals(selected.name())) selected = Waypoints.rename(selected, text);
        });
        addRenderableWidget(nameBox);
    }

    private List<Waypoints.Point> shown() {
        List<Waypoints.Point> all = Waypoints.here();
        scroll = Math.max(0, Math.min(scroll, all.size() - MAX));
        return all.subList(scroll, Math.min(all.size(), scroll + MAX));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, true);
        int x = left();
        int y = top();
        title(g, "WAYPOINT", y - 6, 2.0F);
        g.centeredText(font, "B salva, rotella scorre, clicca un nome per cambiarlo",
                width / 2, y + 18, Theme.GRAY);
        int rowY = y + 34;
        for (Waypoints.Point p : shown()) {
            g.fill(x, rowY, x + W, rowY + 18, p.equals(selected) ? Theme.HOVER : Theme.ROW);
            g.text(font, font.plainSubstrByWidth(p.name(), 92), x + 6, rowY + 5, Theme.WHITE, false);
            g.text(font, p.x() + " " + p.y() + " " + p.z(), x + 104, rowY + 5, Theme.GRAY, false);
            if (Module.WAYCOLORS.enabled) g.fill(x + W - 68, rowY + 4, x + W - 58, rowY + 14, p.shownColor());
            g.text(font, p.visible() ? "Si" : "No", x + W - 44, rowY + 5,
                    p.visible() ? Theme.ACCENT : Theme.GRAY, false);
            g.text(font, "X", x + W - 14, rowY + 5, Theme.RED, false);
            rowY += 20;
        }
        g.text(font, "Nome:", x + 6, y + 184, Theme.WHITE, false);
        super.extractRenderState(g);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        List<Waypoints.Point> list = shown();
        double mx = event.x() - left();
        int index = (int) Math.floor((event.y() - top() - 34) / 20);
        if (mx >= 0 && mx < W && index >= 0 && index < list.size()) {
            Waypoints.Point p = list.get(index);
            if (mx >= W - 22) {
                Waypoints.remove(p);
                selected = null;
                nameBox.setValue("");
            } else if (mx >= W - 52) {
                Waypoints.Point updated = Waypoints.toggle(p);
                if (p.equals(selected)) selected = updated;
            } else if (Module.WAYCOLORS.enabled && mx >= W - 74) {
                Waypoints.Point updated = Waypoints.nextColor(p);
                if (p.equals(selected)) selected = updated;
            } else {
                selected = null;
                nameBox.setValue(p.name());
                selected = p;
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= (int) Math.signum(scrollY);
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
