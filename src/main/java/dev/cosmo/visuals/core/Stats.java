package dev.cosmo.visuals.core;

import net.minecraft.client.Minecraft;

import java.util.ArrayDeque;

/** Own FPS and CPS counters (frame based, no dependency on Minecraft internals). */
public final class Stats {
    private static int frames, fps;
    private static long windowStart = System.currentTimeMillis();
    private static boolean attackDown, useDown;
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT = new ArrayDeque<>();

    private Stats() {}

    /** call once per drawn frame */
    public static void frame(Minecraft mc) {
        long now = System.currentTimeMillis();
        frames++;
        if (now - windowStart >= 1000) {
            fps = frames;
            frames = 0;
            windowStart = now;
        }
        boolean a = mc.options.keyAttack.isDown();
        if (a && !attackDown) LEFT.addLast(now);
        attackDown = a;
        boolean u = mc.options.keyUse.isDown();
        if (u && !useDown) RIGHT.addLast(now);
        useDown = u;
    }

    private static int count(ArrayDeque<Long> q) {
        long now = System.currentTimeMillis();
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
        return q.size();
    }

    public static int fps() {
        return fps;
    }

    public static int cpsLeft() {
        return count(LEFT);
    }

    public static int cpsRight() {
        return count(RIGHT);
    }
}
