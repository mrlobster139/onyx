package dev.lobster;

/** Zoom animato. La rotellina regola l'ingrandimento mentre tieni premuto il tasto. */
public final class Zoom {
    private static boolean active;
    private static float target = 3.0F;
    private static float current = 1.0F;
    private static long last = System.nanoTime();

    public static void tick(boolean pressed) {
        if (pressed && !active) target = 3.0F;
        active = pressed;
    }

    public static boolean active() { return active; }

    public static void scroll(double amount) {
        if (amount == 0) return;
        target = Math.max(1.5F, Math.min(20.0F, target * (amount > 0 ? 1.25F : 0.8F)));
    }

    /** Chiamato a ogni fotogramma: si avvicina dolcemente al valore voluto. */
    public static float factor() {
        long now = System.nanoTime();
        float seconds = Math.min(0.1F, (now - last) / 1.0e9F);
        last = now;
        float goal = active ? target : 1.0F;
        current += (goal - current) * (1.0F - (float) Math.exp(-14.0F * seconds));
        return current;
    }
}
