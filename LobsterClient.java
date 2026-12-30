package dev.lobster;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class LobsterClient implements ClientModInitializer {
    /** Schermata originale richiesta apposta: non va sostituita. */
    public static Screen allowed;
    private KeyMapping menuKey;
    private KeyMapping zoomKey;
    private KeyMapping saveKey;
    private KeyMapping lookKey;
    private boolean boosted;
    private boolean wasDead;
    private boolean addedNightVision;

    public static KeyMapping[] keys;

    @Override
    public void onInitializeClient() {
        Config.load();
        Waypoints.load();

        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("lobster", "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lobster.menu", InputConstants.KEY_RSHIFT, category));
        zoomKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lobster.zoom", InputConstants.KEY_C, category));
        saveKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lobster.save", InputConstants.KEY_B, category));

        lookKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.lobster.freelook", InputConstants.KEY_LALT, category));

        HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR,
                Identifier.fromNamespaceAndPath("lobster", "saturation"), graphics -> Saturation.draw(graphics));

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> graphics -> {
            if (Module.CROSSHAIR.enabled) Crosshair.hud(graphics);
            else original.extractRenderState(graphics);
        });

        keys = new KeyMapping[] {menuKey, zoomKey, saveKey, lookKey};

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("lobster", "hud"),
                graphics -> Hud.draw(graphics));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("lobster", "chat"), graphics -> Hud.chat(graphics));

        LevelRenderEvents.BEFORE_GIZMOS.register(context -> outline());
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void outline() {
        Minecraft mc = Minecraft.getInstance();
        if (!Module.OUTLINE.enabled || mc.player == null || mc.level == null) return;
        HitResult hit = mc.player.pick(mc.player.blockInteractionRange(), 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = ((BlockHitResult) hit).getBlockPos();
        var shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        if (shape.isEmpty()) return;
        Gizmos.cuboid(shape.bounds().move(pos).inflate(0.002),
                GizmoStyle.strokeAndFill(Theme.ACCENT, 3.0F, Theme.alpha(Theme.ACCENT, 0x30)));
    }

    private void tick(Minecraft mc) {
        // Sostituisce menu principale e menu di pausa con quelli Lobster
        Screen screen = mc.gui.screen();
        if (screen != null && screen != allowed) {
            if (screen.getClass() == TitleScreen.class) mc.gui.setScreen(new LobsterTitleScreen());
            else if (screen.getClass() == PauseScreen.class) mc.gui.setScreen(new LobsterPauseScreen());
        }

        while (menuKey.consumeClick()) mc.gui.setScreen(new MenuScreen());
        while (saveKey.consumeClick()) Waypoints.addCurrent();

        // Freelook: attivo finché tieni premuto Alt
        if (Module.FREELOOK.enabled && lookKey.isDown() && mc.player != null) {
            Freelook.start(mc);
        } else {
            Freelook.stop(mc);
        }

        Zoom.tick(mc.gui.screen() == null && zoomKey.isDown());

        // Sfondo chat: toglie quello originale per mostrare il nostro
        var opacity = mc.options.textBackgroundOpacity();
        if (Module.CHATBG.enabled && Config.chatOpacity < 0) {
            Config.chatOpacity = opacity.get();
            opacity.set(0.0);
            Config.save();
        } else if (!Module.CHATBG.enabled && Config.chatOpacity >= 0) {
            opacity.set(Config.chatOpacity);
            Config.chatOpacity = -1;
            Config.save();
        }

        if (mc.player == null) return;

        Presence.tick(mc);

        boolean dead = mc.player.isDeadOrDying();
        if (dead && !wasDead && Module.DEATH.enabled) Waypoints.addDeath();
        wasDead = dead;

        // Volo veloce, solo in creativa
        var abilities = mc.player.getAbilities();
        if (mc.player.isCreative() && Config.flyBoost > 1.0F) {
            abilities.setFlyingSpeed(0.05F * Config.flyBoost);
            boosted = true;
        } else if (boosted) {
            abilities.setFlyingSpeed(0.05F);
            boosted = false;
        }

        // Fullbright: visione notturna solo lato client
        if (Module.FULLBRIGHT.enabled) {
            if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                        MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            addedNightVision = false;
        }

        if (Module.SPRINT.enabled && mc.options.keyUp.isDown()) {
            mc.options.keySprint.setDown(true);
        }
    }
}
