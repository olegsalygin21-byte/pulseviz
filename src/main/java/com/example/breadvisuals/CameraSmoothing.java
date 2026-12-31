package com.example.breadvisuals;

import net.minecraft.client.player.LocalPlayer;

/** Spreads each mouse movement over several frames. The total rotation stays the same. */
public final class CameraSmoothing {
    private static double pendingX;
    private static double pendingY;
    private static long last;

    private CameraSmoothing() {}

    public static void turn(LocalPlayer player, double x, double y) {
        long now = System.nanoTime();
        double dt = (now - last) / 1e9;
        last = now;
        if (!Config.get("smooth_turn") || dt > 0.2) {
            pendingX = 0;
            pendingY = 0;
            player.turn(x, y);
            return;
        }
        pendingX += x;
        pendingY += y;
        double part = 1 - Math.exp(-dt * (40 - 36 * Settings.get("turn_strength")));
        player.turn(pendingX * part, pendingY * part);
        pendingX -= pendingX * part;
        pendingY -= pendingY * part;
    }
}
