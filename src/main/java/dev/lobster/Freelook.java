package dev.lobster;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/** Ruota la telecamera senza girare il personaggio. */
public final class Freelook {
    public static boolean active;
    public static float yaw, pitch;
    private static CameraType previous;

    public static void start(Minecraft mc) {
        if (active) return;
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        previous = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        active = true;
    }

    public static void stop(Minecraft mc) {
        if (!active) return;
        active = false;
        mc.options.setCameraType(previous);
    }

    /** Stessa sensibilità usata dal gioco per il personaggio. */
    public static void turn(double dx, double dy) {
        yaw += (float) dx * 0.15F;
        pitch = Math.max(-90.0F, Math.min(90.0F, pitch + (float) dy * 0.15F));
    }
}
