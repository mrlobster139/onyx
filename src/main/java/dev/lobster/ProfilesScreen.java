package dev.lobster;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

public class ProfilesScreen extends LobsterScreen {
    private final Screen parent;

    public ProfilesScreen(Screen parent) {
        super("Profili");
        this.parent = parent;
    }

    private int left() { return width / 2 - 100; }
    private int top() { return height / 2 - 60; }

    @Override
    protected void init() {
        buttons.clear();
        for (int i = 1; i <= 3; i++) {
            int number = i;
            int y = top() + (i - 1) * 24;
            button("Salva", left() + 70, y, 62, () -> {
                Config.saveProfile(number);
            });
            button("Carica", left() + 138, y, 62, () -> {
                Config.loadProfile(number);
            });
        }
        button("Indietro", width / 2 - 50, top() + 100, 100, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, minecraft.level != null);
        title(g, "PROFILI", top() - 30, 2.0F);
        for (int i = 1; i <= 3; i++) {
            int y = top() + (i - 1) * 24 + 5;
            g.text(font, "Profilo " + i, left(), y, Config.hasProfile(i) ? Theme.WHITE : Theme.GRAY, false);
        }
        drawButtons(g);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
