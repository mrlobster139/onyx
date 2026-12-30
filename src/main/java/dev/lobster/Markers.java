package dev.lobster;

import dev.lobster.mixin.AvatarAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

/** Indicatori sullo schermo: waypoint e aragosta accanto agli utenti Lobster. */
public final class Markers {
    private static final String[] LOBSTER = {
        "rr.....rr",
        "r.r...r.r",
        "rr.....rr",
        ".r.k.k.r.",
        "..rrrrr..",
        ".r.rrr.r.",
        "...rrr...",
        "....r....",
        "..rrrrr.."
    };

    /** Restituisce {destra, alto, profondita} del punto rispetto alla telecamera. */
    private static double[] camera(Minecraft mc, Vec3 target, float partial) {
        double yaw = Math.toRadians(View.yaw);
        double pitch = Math.toRadians(View.pitch);
        Vec3 forward = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3 up = right.cross(forward);
        Vec3 eye = mc.player.getEyePosition(partial);
        // in terza persona la telecamera sta circa 4 blocchi dietro (o davanti)
        if (!mc.options.getCameraType().isFirstPerson()) eye = eye.subtract(forward.scale(4));
        Vec3 d = target.subtract(eye);
        return new double[] {d.dot(right), d.dot(up), d.dot(forward)};
    }

    private static double focal(GuiGraphicsExtractor g) {
        return g.guiHeight() / 2.0 / Math.tan(Math.toRadians(View.fov) / 2.0);
    }

    public static void waypoints(GuiGraphicsExtractor g, Minecraft mc) {
        if (mc.level == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        String dimension = mc.level.dimension().identifier().getPath();
        double halfW = g.guiWidth() / 2.0;
        double halfH = g.guiHeight() / 2.0;
        for (Waypoints.Point p : Waypoints.here()) {
            if (!p.visible() || !p.dimension().equals(dimension)) continue;
            Vec3 target = new Vec3(p.x() + 0.5, p.y() + 1.0, p.z() + 0.5);
            double[] c = camera(mc, target, partial);
            double dx = c[0] * focal(g) / Math.max(0.05, Math.abs(c[2]));
            double dy = -c[1] * focal(g) / Math.max(0.05, Math.abs(c[2]));
            double limitX = halfW - 30;
            double limitY = halfH - 30;
            if (c[2] <= 0 || Math.abs(dx) > limitX || Math.abs(dy) > limitY) {
                // fuori vista: si ferma sul bordo, dalla parte giusta
                if (c[2] <= 0 && Math.abs(dx) + Math.abs(dy) < 1) dy = 1;
                double k = Math.min(limitX / Math.max(0.001, Math.abs(dx)), limitY / Math.max(0.001, Math.abs(dy)));
                dx *= k;
                dy *= k;
            }
            int x = (int) (halfW + dx);
            int y = (int) (halfH + dy);
            String text = p.name() + "  " + Math.round(mc.player.position().distanceTo(target)) + "m";
            int w = mc.font.width(text) / 2 + 3;
            g.fill(x - 2, y - 2, x + 3, y + 3, p.shownColor());
            g.fill(x - w, y + 5, x + w, y + 17, Theme.PANEL);
            g.centeredText(mc.font, text, x, y + 7, Theme.WHITE);
        }
    }

    public static void users(GuiGraphicsExtractor g, Minecraft mc) {
        if (mc.level == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (AbstractClientPlayer other : mc.level.players()) {
            if (other == mc.player || other.isInvisible() || other.isDiscrete()) continue;
            byte mode = other.getEntityData().get(AvatarAccessor.lobster$mode());
            if ((mode & 0x80) == 0 || !mc.player.hasLineOfSight(other)) continue;
            Vec3 tag = other.getPosition(partial).add(0, other.getBbHeight() + 0.4, 0);
            double[] c = camera(mc, tag, partial);
            if (c[2] <= 0.5 || c[2] > 48) continue;
            double pixelsPerBlock = focal(g) / c[2];
            // il nome nel mondo e' largo circa 0.025 blocchi per pixel di testo
            double half = mc.font.width(other.getDisplayName().getString()) * 0.0125;
            float size = (float) (0.25 * pixelsPerBlock);
            double x = g.guiWidth() / 2.0 + (c[0] - half) * pixelsPerBlock - size - 2;
            double y = g.guiHeight() / 2.0 - c[1] * pixelsPerBlock - size / 2;
            icon(g, (float) x, (float) y, size / 9.0F);
        }
    }

    private static void icon(GuiGraphicsExtractor g, float x, float y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                char pixel = LOBSTER[row].charAt(col);
                if (pixel == '.') continue;
                g.fill(col, row, col + 1, row + 1, pixel == 'k' ? 0xFF000000 : 0xFFE63B2E);
            }
        }
        g.pose().popMatrix();
    }
}
