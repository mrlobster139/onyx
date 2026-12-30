package dev.lobster;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

/** Cambia i tasti del client: clicca una riga, poi premi il nuovo tasto. */
public class KeysScreen extends LobsterScreen {
    private static final String[] NAMES = {"Apri menu", "Zoom", "Salva coordinate", "Freelook"};
    private final Screen parent;
    private int waiting = -1;

    public KeysScreen(Screen parent) {
        super("Tasti");
        this.parent = parent;
    }

    private int left() { return width / 2 - 100; }
    private int top() { return height / 2 - 60; }

    @Override
    protected void init() {
        buttons.clear();
        button("Indietro", width / 2 - 50, top() + 120, 100, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, minecraft.level != null);
        title(g, "TASTI", top() - 30, 2.0F);
        for (int i = 0; i < NAMES.length; i++) {
            int y = top() + i * 22;
            g.fill(left(), y, left() + 200, y + 20, i == waiting ? Theme.HOVER : Theme.ROW);
            g.text(font, NAMES[i], left() + 8, y + 6, Theme.WHITE, false);
            String key = i == waiting ? "Premi un tasto..."
                    : LobsterClient.keys[i].getTranslatedKeyMessage().getString();
            g.text(font, key, left() + 192 - font.width(key), y + 6, Theme.ACCENT, false);
        }
        g.centeredText(font, "Esc per annullare", width / 2, top() + 98, Theme.GRAY);
        drawButtons(g);
    }

    private void bind(InputConstants.Key key) {
        KeyMapping mapping = LobsterClient.keys[waiting];
        mapping.setKey(key);
        KeyMapping.resetMapping();
        minecraft.options.save();
        waiting = -1;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waiting < 0) return super.keyPressed(event);
        if (event.isEscape()) waiting = -1;
        else bind(InputConstants.getKey(event));
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // i tasti laterali e la rotellina premuta si possono assegnare
        if (waiting >= 0 && event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return true;
        }
        int row = (int) Math.floor((event.y() - top()) / 22);
        if (event.x() >= left() && event.x() < left() + 200 && row >= 0 && row < NAMES.length) {
            waiting = row;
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
