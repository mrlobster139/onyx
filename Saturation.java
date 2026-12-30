package dev.lobster;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

/** Contorno giallo attorno ai cosciotti del gioco, in base alla saturazione. */
public final class Saturation {
    private static final Identifier SPRITE =
            Identifier.withDefaultNamespace("textures/gui/sprites/hud/food_empty.png");
    private static boolean[][] outline;
    private static long loadedAt;

    /** I pixel di bordo della sagoma; segue anche il resource pack in uso. */
    private static boolean[][] outline(Minecraft mc) {
        if (System.currentTimeMillis() - loadedAt < 5000) return outline;
        loadedAt = System.currentTimeMillis();
        var resource = mc.getResourceManager().getResource(SPRITE);
        if (resource.isEmpty()) return outline;
        try (var in = resource.get().open()) {
            BufferedImage image = ImageIO.read(in);
            boolean[][] result = new boolean[image.getWidth()][image.getHeight()];
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    result[x][y] = solid(image, x, y) && (!solid(image, x - 1, y) || !solid(image, x + 1, y)
                            || !solid(image, x, y - 1) || !solid(image, x, y + 1));
                }
            }
            outline = result;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return outline;
    }

    private static boolean solid(BufferedImage image, int x, int y) {
        return x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()
                && (image.getRGB(x, y) >>> 24) > 32;
    }

    /** In singleplayer il valore esatto e' nel server interno; online si usa quello ricevuto. */
    private static float saturation(Minecraft mc) {
        var server = mc.getSingleplayerServer();
        if (server != null) {
            var player = server.getPlayerList().getPlayer(mc.player.getUUID());
            if (player != null) return player.getFoodData().getSaturationLevel();
        }
        return mc.player.getFoodData().getSaturationLevel();
    }

    public static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (!Module.SATURATION.enabled || mc.player == null) return;
        if (mc.player.isCreative() || mc.player.isSpectator()
                || mc.player.getVehicle() instanceof LivingEntity) return;
        boolean[][] shape = outline(mc);
        if (shape == null) return;
        float saturation = saturation(mc);
        int size = shape.length;
        int right = g.guiWidth() / 2 + 91;
        int top = g.guiHeight() - 39;
        for (int i = 0; i < 10; i++) {
            float amount = saturation - i * 2;
            if (amount <= 0) break;
            int left = right - i * 8 - 9;
            // poca saturazione: solo la parte destra del contorno
            int from = amount >= 1.5F ? 0 : amount >= 0.5F ? size / 2 : size * 2 / 3;
            for (int x = from; x < size; x++) {
                for (int y = 0; y < shape[x].length; y++) {
                    if (shape[x][y]) {
                        int px = left + x * 9 / size;
                        int py = top + y * 9 / size;
                        g.fill(px, py, px + 1, py + 1, 0xFFFFD83D);
                    }
                }
            }
        }
    }
}
