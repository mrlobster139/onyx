package dev.lobster;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lobster.properties");
    /** Opacità originale dello sfondo chat, per poterla ripristinare. -1 = non modificata. */
    public static double chatOpacity = -1;

    /** Moltiplicatore di volo in creativa: 1, 1.5, 2 o 4. */
    public static float flyBoost = 1.0F;

    static {
        Theme.setBackground(0x0A0C12);
    }

    /** Recupera le impostazioni salvate quando il client si chiamava diversamente. */
    static void migrate(Path target, String oldName) {
        Path old = target.resolveSibling(oldName);
        if (Files.exists(target) || !Files.exists(old)) return;
        try {
            Files.copy(old, target);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        migrate(FILE, "onyx.properties");
        loadFrom(FILE);
    }

    private static Path profile(int number) {
        return FILE.resolveSibling("lobster-profile-" + number + ".properties");
    }

    public static boolean hasProfile(int number) {
        return Files.exists(profile(number));
    }

    public static void saveProfile(int number) {
        saveTo(profile(number));
    }

    public static void loadProfile(int number) {
        double opacity = chatOpacity;
        boolean profiles = Module.PROFILES.enabled;
        loadFrom(profile(number));
        // stato del gioco, non preferenze: non va preso dal profilo
        chatOpacity = opacity;
        Module.PROFILES.enabled = profiles;
        save();
    }

    private static void loadFrom(Path file) {
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(file)) {
            p.load(in);
            for (Module m : Module.values()) {
                m.enabled = Boolean.parseBoolean(p.getProperty(m.name(), String.valueOf(m.def)));
            }
            for (Hud.Element e : Hud.Element.values()) {
                e.x = Integer.parseInt(p.getProperty(e.name() + ".x", "-1"));
                e.y = Integer.parseInt(p.getProperty(e.name() + ".y", "-1"));
                e.scale = Float.parseFloat(p.getProperty(e.name() + ".scale", "1.0"));
            }
            for (Hud.Element e : Hud.Element.values()) {
                e.background = Boolean.parseBoolean(p.getProperty(e.name() + ".bg", "true"));
            }
            flyBoost = Float.parseFloat(p.getProperty("flyBoost", "1.0"));
            Theme.ACCENT = 0xFF000000 | Integer.parseInt(p.getProperty("accent", String.valueOf(0x2F7BFF)));
            Theme.setBackground(Integer.parseInt(p.getProperty("background", String.valueOf(0x0A0C12))));
            Crosshair.shape = Integer.parseInt(p.getProperty("cross.shape", "0"));
            Crosshair.size = Integer.parseInt(p.getProperty("cross.size", "4"));
            Crosshair.color = Integer.parseInt(p.getProperty("cross.color", String.valueOf(0xFFFFFF)));
            chatOpacity = Double.parseDouble(p.getProperty("chatOpacity", "-1"));
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        saveTo(FILE);
    }

    private static void saveTo(Path file) {
        Properties p = new Properties();
        for (Module m : Module.values()) p.setProperty(m.name(), String.valueOf(m.enabled));
        for (Hud.Element e : Hud.Element.values()) {
            p.setProperty(e.name() + ".x", String.valueOf(e.x));
            p.setProperty(e.name() + ".y", String.valueOf(e.y));
            p.setProperty(e.name() + ".scale", String.valueOf(e.scale));
        }
        for (Hud.Element e : Hud.Element.values()) {
            p.setProperty(e.name() + ".bg", String.valueOf(e.background));
        }
        p.setProperty("flyBoost", String.valueOf(flyBoost));
        p.setProperty("accent", String.valueOf(Theme.ACCENT & 0xFFFFFF));
        p.setProperty("background", String.valueOf(Theme.BLACK & 0xFFFFFF));
        p.setProperty("cross.shape", String.valueOf(Crosshair.shape));
        p.setProperty("cross.size", String.valueOf(Crosshair.size));
        p.setProperty("cross.color", String.valueOf(Crosshair.color));
        p.setProperty("chatOpacity", String.valueOf(chatOpacity));
        try (var out = Files.newOutputStream(file)) {
            p.store(out, "Lobster Client");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
