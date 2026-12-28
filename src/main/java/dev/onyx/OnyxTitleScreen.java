package dev.onyx;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

public class OnyxTitleScreen extends OnyxScreen {
    public OnyxTitleScreen() {
        super("Onyx Client");
    }

    @Override
    protected void init() {
        buttons.clear();
        int x = width / 2 - 80;
        int y = height / 2 - 30;
        button("Giocatore singolo", x, y, 160, () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        button("Multigiocatore", x, y + 22, 160, () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
        button("Impostazioni Onyx", x, y + 44, 160, () -> minecraft.gui.setScreen(new MenuScreen(this)));
        button("Opzioni", x, y + 66, 160,
                                () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)));
        button("Esci dal gioco", x, y + 88, 160, () -> minecraft.stop());
        button("Menu originale", width - 90, 6, 84, () -> {
            TitleScreen vanilla = new TitleScreen();
            OnyxClient.allowed = vanilla;
            minecraft.gui.setScreen(vanilla);
        });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, false);
        title(g, "ONYX CLIENT", height / 2 - 80, 3.5F);
        g.centeredText(font, "Pulito. Blu. Nero.", width / 2, height / 2 - 46, Theme.GRAY);
        g.text(font, "Minecraft 26.4", 4, height - 11, Theme.GRAY, false);
        g.centeredText(font, "v1.1 (Fabric) - " + minecraft.getUser().getName(), width / 2, height - 11, Theme.GRAY);
        drawButtons(g);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
