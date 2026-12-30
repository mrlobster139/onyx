package dev.lobster;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ClientLevel;

public class LobsterPauseScreen extends LobsterScreen {
    public LobsterPauseScreen() {
        super("Pausa");
    }

    @Override
    protected void init() {
        buttons.clear();
        int x = width / 2 - 80;
        int y = height / 2 - 40;
        button("Torna al gioco", x, y, 160, () -> minecraft.gui.setScreen(null));
        button("Impostazioni Lobster", x, y + 22, 160, () -> minecraft.gui.setScreen(new MenuScreen(this)));
        button("Opzioni", x, y + 44, 160,
                () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)));
        button("Progressi, LAN e altro", x, y + 66, 160, () -> {
            PauseScreen vanilla = new PauseScreen(true);
            LobsterClient.allowed = vanilla;
            minecraft.gui.setScreen(vanilla);
        });
        button(minecraft.getSingleplayerServer() != null ? "Salva ed esci" : "Disconnetti", x, y + 88, 160,
                () -> minecraft.disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        background(g, true);
        title(g, "LOBSTER CLIENT", height / 2 - 76, 2.5F);
        drawButtons(g);
    }
}
