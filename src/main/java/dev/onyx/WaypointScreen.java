package dev.onyx;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class WaypointScreen extends Screen {
    private static final int W = 240;
    private static final int MAX = 8;

    public WaypointScreen() {
        super(Component.literal("Coordinate salvate"));
    }

    /** Le ultime salvate, al massimo otto. */
    private List<Waypoints.Point> shown() {
        List<Waypoints.Point> all = Waypoints.here();
        return all.subList(Math.max(0, all.size() - MAX), all.size());
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - (50 + MAX * 18)) / 2; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = left();
        int y = top();
        g.fill(x, y, x + W, y + 50 + MAX * 18, Theme.BLACK);
        g.fill(x, y, x + W, y + 2, Theme.ACCENT);
        g.centeredText(font, "COORDINATE SALVATE", width / 2, y + 10, Theme.ACCENT);
        g.centeredText(font, "Premi B in gioco per salvare", width / 2, y + 22, Theme.GRAY);
        int rowY = y + 40;
        for (Waypoints.Point p : shown()) {
            g.text(font, p.x() + "  " + p.y() + "  " + p.z() + "   " + p.dimension(),
                    x + 10, rowY + 5, Theme.WHITE, false);
            g.text(font, "X", x + W - 18, rowY + 5, Theme.RED, false);
            rowY += 18;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        List<Waypoints.Point> list = shown();
        int index = (int) Math.floor((event.y() - top() - 40) / 18);
        if (event.x() >= left() + W - 26 && event.x() < left() + W && index >= 0 && index < list.size()) {
            Waypoints.remove(list.get(index));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
