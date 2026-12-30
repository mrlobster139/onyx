package dev.lobster;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

/** Coordinate salvate, separate per mondo o server. */
public final class Waypoints {
    public record Point(String world, String dimension, int x, int y, int z, String name, boolean visible) {}

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lobster-coords.tsv");
    public static final List<Point> ALL = new ArrayList<>();

    public static String world() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return mc.getSingleplayerServer().getWorldData().getLevelName();
        }
        return mc.getCurrentServer() != null ? mc.getCurrentServer().ip : "altro";
    }

    public static List<Point> here() {
        String world = world();
        return ALL.stream().filter(p -> p.world().equals(world)).toList();
    }

    public static void addCurrent() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        Point p = new Point(world(), mc.level.dimension().identifier().getPath(),
                mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(),
                "Punto " + (here().size() + 1), true);
        ALL.add(p);
        save();
        Hud.message("X " + p.x() + "  Y " + p.y() + "  Z " + p.z());
    }

    public static void remove(Point p) {
        ALL.remove(p);
        save();
    }

    public static Point rename(Point old, String name) {
        return replace(old, new Point(old.world(), old.dimension(), old.x(), old.y(), old.z(),
                name.replace("\t", " "), old.visible()));
    }

    public static Point toggle(Point old) {
        return replace(old, new Point(old.world(), old.dimension(), old.x(), old.y(), old.z(),
                old.name(), !old.visible()));
    }

    private static Point replace(Point old, Point updated) {
        int index = ALL.indexOf(old);
        if (index < 0) return old;
        ALL.set(index, updated);
        save();
        return updated;
    }

    public static void load() {
        Config.migrate(FILE, "onyx-coords.tsv");
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] s = line.split("\t");
                if (s.length < 5) continue;
                ALL.add(new Point(s[0], s[1], Integer.parseInt(s[2]), Integer.parseInt(s[3]), Integer.parseInt(s[4]),
                        s.length > 5 ? s[5] : "Punto " + (ALL.size() + 1),
                        s.length <= 6 || Boolean.parseBoolean(s[6])));
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    private static void save() {
        List<String> lines = ALL.stream()
                .map(p -> String.join("\t", p.world(), p.dimension(), "" + p.x(), "" + p.y(), "" + p.z(),
                        p.name(), String.valueOf(p.visible())))
                .toList();
        try {
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
