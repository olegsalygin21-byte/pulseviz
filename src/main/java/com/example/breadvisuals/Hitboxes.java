package com.example.breadvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class Hitboxes {
    private Hitboxes() {}

    /** A ring that glides up and down the entity under the crosshair. */
    private static void ring(LivingEntity e, float partial) {
        var base = e.getPosition(partial);
        double time = System.currentTimeMillis() / 350.0 * Settings.get("ring_speed");
        double radius = e.getBbWidth() * Settings.get("ring_radius");
        for (int layer = 0; layer < 4; layer++) {
            double y = base.y + e.getBbHeight() * (0.5 + 0.5 * Math.sin(time - layer * 0.25));
            int color = (255 - layer * 60) << 24 | (Draw.ACCENT & 0xFFFFFF);
            for (int i = 0; i < 32; i++) {
                double a = Math.PI * 2 * i / 32;
                double b = Math.PI * 2 * (i + 1) / 32;
                Gizmos.line(new Vec3(base.x + Math.cos(a) * radius, y, base.z + Math.sin(a) * radius),
                        new Vec3(base.x + Math.cos(b) * radius, y, base.z + Math.sin(b) * radius), color, 3f);
            }
        }
    }

    /** Depth tested like F3+B: nothing is visible through walls. */
    public static void emit() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Visuals.emit(mc, partial);
        if (Config.get("target_ring") && mc.crosshairPickEntity instanceof LivingEntity target && !target.isInvisible()) {
            ring(target, partial);
        }
        if (!Config.get("hitboxes")) return;
        int color = Draw.ACCENT;
        GizmoStyle style = switch (Config.option("hitboxes")) {
            case 1 -> GizmoStyle.stroke(color, Settings.get("box_width") * 2);
            case 2 -> GizmoStyle.strokeAndFill(color, Settings.get("box_width"), 0x33000000 | (color & 0xFFFFFF));
            default -> GizmoStyle.stroke(color, Settings.get("box_width"));
        };
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity) || e == mc.player || e.isInvisible()
                    || e.distanceToSqr(mc.player) > 48 * 48) continue;
            Gizmos.cuboid(e.getBoundingBox().move(e.getPosition(partial).subtract(e.position())), style);
        }
    }
}
