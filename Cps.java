package dev.lobster;

import java.util.ArrayDeque;

/** Clic nell'ultimo secondo. */
public final class Cps {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();

    public static void click(boolean left) {
        (left ? LEFT : RIGHT).add(System.currentTimeMillis());
    }

    public static int get(boolean left) {
        ArrayDeque<Long> clicks = left ? LEFT : RIGHT;
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peek() < limit) clicks.poll();
        return clicks.size();
    }
}
