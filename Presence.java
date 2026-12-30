package dev.lobster;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.client.Minecraft;

/** Segnala che usi Lobster e controlla chi altro lo usa, tramite il database Firebase. */
public final class Presence {
    private static final String URL =
            "https://lobster-client-default-rtdb.europe-west1.firebasedatabase.app/users/";

    private record Entry(boolean user, long checkAgain) {}

    private static final Map<UUID, Entry> CACHE = new ConcurrentHashMap<>();
    private static final ExecutorService NETWORK = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Lobster presenza");
        thread.setDaemon(true);
        return thread;
    });
    private static long nextPing;
    private static volatile long clockOffset;

    /** Ogni 30 secondi aggiorna la propria presenza. */
    public static void tick(Minecraft mc) {
        if (!Module.USERS.enabled || mc.player == null) return;
        long now = System.currentTimeMillis();
        if (now < nextPing) return;
        nextPing = now + 30_000;
        UUID own = mc.player.getUUID();
        if (own.version() != 4) return;
        NETWORK.execute(() -> {
            String answer = request(own, "{\".sv\":\"timestamp\"}");
            if (answer != null) {
                try {
                    // corregge un eventuale orologio del PC sbagliato
                    clockOffset = Long.parseLong(answer) - System.currentTimeMillis();
                } catch (NumberFormatException ignored) {
                }
            }
        });
    }

    /** Risponde subito dalla memoria; se serve, chiede al database in sottofondo. */
    public static boolean isUser(UUID id) {
        // gli NPC dei server non hanno un UUID di versione 4
        if (id.version() != 4) return false;
        long now = System.currentTimeMillis();
        Entry entry = CACHE.get(id);
        if (entry == null || now > entry.checkAgain()) {
            boolean previous = entry != null && entry.user();
            CACHE.put(id, new Entry(previous, now + 30_000));
            NETWORK.execute(() -> {
                String answer = request(id, null);
                if (answer == null) return;
                boolean user = false;
                if (!answer.equals("null")) {
                    try {
                        user = System.currentTimeMillis() + clockOffset - Long.parseLong(answer) < 90_000;
                    } catch (NumberFormatException ignored) {
                    }
                }
                CACHE.put(id, new Entry(user, System.currentTimeMillis() + (user ? 60_000 : 20_000)));
            });
        }
        return entry != null && entry.user();
    }

    /** GET se body e' null, altrimenti PUT. Restituisce null se qualcosa va storto. */
    private static String request(UUID id, String body) {
        try {
            var link = URI.create(URL + id.toString().replace("-", "") + ".json").toURL();
            HttpURLConnection connection = (HttpURLConnection) link.openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4000);
            if (body != null) {
                connection.setRequestMethod("PUT");
                connection.setDoOutput(true);
                try (var out = connection.getOutputStream()) {
                    out.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            if (connection.getResponseCode() != 200) return null;
            try (var in = connection.getInputStream()) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            }
        } catch (IOException e) {
            return null;
        }
    }
}
