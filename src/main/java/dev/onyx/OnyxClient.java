package dev.onyx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class OnyxClient implements ClientModInitializer {
    private KeyMapping menuKey;
    private KeyMapping zoomKey;
    private Integer previousFov;

    @Override
    public void onInitializeClient() {
        Config.load();

        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("onyx", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.onyx.menu", InputConstants.KEY_RSHIFT, category));
        zoomKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.onyx.zoom", InputConstants.KEY_C, category));

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("onyx", "hud"),
                (graphics, delta) -> Hud.draw(graphics));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        while (menuKey.consumeClick()) mc.gui.setScreen(new MenuScreen());

        // Zoom: abbassa il FOV finché tieni premuto il tasto
        var fov = mc.options.fov();
        if (zoomKey.isDown() && previousFov == null) {
            previousFov = fov.get();
            fov.set(30);
        } else if (!zoomKey.isDown() && previousFov != null) {
            fov.set(previousFov);
            previousFov = null;
        }

        if (Module.SPRINT.enabled && mc.player != null && mc.options.keyUp.isDown()) {
            mc.options.keySprint.setDown(true);
        }
    }
}
