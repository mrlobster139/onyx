package dev.onyx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("onyx.properties");
    /** Opacità originale dello sfondo chat, per poterla ripristinare. -1 = non modificata. */
    public static double chatOpacity = -1;

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(FILE)) {
            p.load(in);
            for (Module m : Module.values()) {
                m.enabled = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.def)));
            }
            for (Hud.Element e : Hud.Element.values()) {
                e.x = Integer.parseInt(p.getProperty(e.name() + ".x", "-1"));
                e.y = Integer.parseInt(p.getProperty(e.name() + ".y", "-1"));
                e.scale = Float.parseFloat(p.getProperty(e.name() + ".scale", "1.0"));
            }
            chatOpacity = Double.parseDouble(p.getProperty("chatOpacity", "-1"));
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), String.valueOf(m.enabled));
        for (Hud.Element e : Hud.Element.values()) {
            p.setProperty(e.name() + ".x", String.valueOf(e.x));
            p.setProperty(e.name() + ".y", String.valueOf(e.y));
            p.setProperty(e.name() + ".scale", String.valueOf(e.scale));
        }
        p.setProperty("chatOpacity", String.valueOf(chatOpacity));
        try (var out = Files.newOutputStream(FILE)) {
            p.store(out, "Onyx Client");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
