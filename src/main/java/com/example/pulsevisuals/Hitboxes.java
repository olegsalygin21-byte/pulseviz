package com.example.pulsevisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class Hitboxes {
    private Hitboxes() {}

    /** Depth tested like F3+B: nothing is visible through walls. */
    public static void emit() {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.get("hitboxes") || mc.level == null || mc.player == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int color = Draw.ACCENT;
        GizmoStyle style = switch (Config.option("hitboxes")) {
            case 1 -> GizmoStyle.stroke(color, 5f);
            case 2 -> GizmoStyle.strokeAndFill(color, 2f, 0x33000000 | (color & 0xFFFFFF));
            default -> GizmoStyle.stroke(color, 2f);
        };
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity) || e == mc.player || e.isInvisible()
                    || e.distanceToSqr(mc.player) > 48 * 48) continue;
            Gizmos.cuboid(e.getBoundingBox().move(e.getPosition(partial).subtract(e.position())), style);
        }
    }
}
