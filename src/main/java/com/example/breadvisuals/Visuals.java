package com.example.breadvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Cosmetic effects: screen overlays, particles and world outlines. */
public final class Visuals {
    public static final String[][] LIST = {
            {"block_overlay", "Block Overlay", "Подсветка блока под прицелом"}, {"china_hat", "China Hat", "Шляпа над тобой (F5)"},
            {"halo", "Halo", "Нимб над головой (F5)"}, {"aura", "Aura", "Искры вокруг тебя"},
            {"fireflies", "Fireflies", "Светлячки вокруг"}, {"snow", "Snowfall", "Снежинки вокруг"},
            {"petals", "Petals", "Лепестки вишни"}, {"flame_trail", "Flame Trail", "Огненный след"},
            {"footsteps", "Footsteps", "Искры под ногами"}, {"kill_effect", "Kill Effect", "Взрыв частиц, когда цель погибла"},
            {"hit_marker", "Hit Marker", "Крестик при ударе"}, {"damage_flash", "Damage Flash", "Красные края при уроне"},
            {"vignette", "Vignette", "Цветные края экрана"}, {"cinematic", "Cinematic Bars", "Киношные полосы"},
            {"color_tint", "Color Tint", "Цветной фильтр"}};

    private static LivingEntity victim;
    private static long victimTime;
    private static int ticks;

    private Visuals() {}

    static void hit(LivingEntity target) {
        victim = target;
        victimTime = System.currentTimeMillis();
    }

    static void tick(Minecraft mc) {
        ticks++;
        var p = mc.player;
        if (victim != null && victim.isDeadOrDying()) {
            if (Config.get("kill_effect") && System.currentTimeMillis() - victimTime < 3000) {
                for (int i = 0; i < 60; i++) {
                    mc.level.addParticle(ParticleTypes.TOTEM_OF_UNDYING, victim.getX(), victim.getY() + 1, victim.getZ(),
                            (Math.random() - 0.5) * 0.6, Math.random() * 0.6, (Math.random() - 0.5) * 0.6);
                }
            }
            if (Config.get("fx_kill") && System.currentTimeMillis() - victimTime < 3000) {
                Packs.burst(mc, "fx_kill", victim.getX(), victim.getY() + 1, victim.getZ(), 60, 0.5);
            }
            victim = null;
        }
        if (Config.get("aura") && ticks % 2 == 0) {
            double a = ticks * 0.3;
            mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + Math.cos(a) * 0.8,
                    p.getY() + 1 + Math.sin(a * 0.5) * 0.7, p.getZ() + Math.sin(a) * 0.8, 0, 0, 0);
        }
        if (Config.get("fireflies")) ambient(mc, ParticleTypes.FIREFLY, 1, 4);
        if (Config.get("snow")) ambient(mc, ParticleTypes.SNOWFLAKE, 3, 6);
        if (Config.get("petals")) ambient(mc, ParticleTypes.CHERRY_LEAVES, 1, 6);
        boolean moving = Features.speed > 1;
        if (Config.get("flame_trail") && moving) {
            mc.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0.01, 0);
        }
        if (Config.get("footsteps") && moving && p.onGround() && ticks % 4 == 0) {
            mc.level.addParticle(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 0.1, p.getZ(), 0, 0, 0);
        }
    }

    private static void ambient(Minecraft mc, SimpleParticleType type, int count, double height) {
        for (int i = 0; i < count; i++) {
            mc.level.addParticle(type, mc.player.getX() + (Math.random() - 0.5) * 16,
                    mc.player.getY() + Math.random() * height, mc.player.getZ() + (Math.random() - 0.5) * 16, 0, 0, 0);
        }
    }

    /** Depth tested outlines, called while the game collects gizmos. */
    static void emit(Minecraft mc, float partial) {
        int rgb = Draw.ACCENT & 0xFFFFFF;
        if (Config.get("block_overlay") && mc.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK) {
            Gizmos.cuboid(new AABB(hit.getBlockPos()).inflate(0.003),
                    GizmoStyle.strokeAndFill(0xFF000000 | rgb, 2.5f, 0x30000000 | rgb));
        }
        square(mc, partial);
        if (Config.get("friends")) {
            for (var other : mc.level.players()) {
                if (other != mc.player && !other.isInvisible() && Config.isFriend(other.getName().getString())) {
                    friend(other, partial);
                }
            }
        }
        if (mc.options.getCameraType().isFirstPerson()) return;
        Vec3 base = mc.player.getPosition(partial);
        double head = base.y + mc.player.getBbHeight();
        double spin = System.currentTimeMillis() / 900.0;
        for (int i = 0; i < 48; i++) {
            double a = spin + Math.PI * 2 * i / 48;
            double b = spin + Math.PI * 2 * (i + 1) / 48;
            if (Config.get("china_hat")) {
                Vec3 rim = new Vec3(base.x + Math.cos(a) * 0.6, head + 0.02, base.z + Math.sin(a) * 0.6);
                Gizmos.line(rim, new Vec3(base.x, head + 0.3, base.z), 0x90000000 | rgb, 3f);
                Gizmos.line(rim, new Vec3(base.x + Math.cos(b) * 0.6, head + 0.02, base.z + Math.sin(b) * 0.6),
                        0xFF000000 | rgb, 3f);
            }
            if (Config.get("halo")) {
                Gizmos.line(new Vec3(base.x + Math.cos(a) * 0.35, head + 0.45, base.z + Math.sin(a) * 0.35),
                        new Vec3(base.x + Math.cos(b) * 0.35, head + 0.45, base.z + Math.sin(b) * 0.35),
                        0xFFFFE27A, 5f);
            }
        }
    }

    /** Four rotating corners on the entity that was just hit, always facing the player. */
    private static void square(Minecraft mc, float partial) {
        if (!Config.get("hit_square") || victim == null || !victim.isAlive() || victim.isInvisible()) return;
        long since = System.currentTimeMillis() - victimTime;
        long total = (long) (Settings.get("square_time") * 1000);
        if (since > total) return;
        Vec3 look = mc.player.getViewVector(partial);
        Vec3 side = look.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-4) return;
        side = side.normalize();
        Vec3 up = side.cross(look).normalize();
        // placed just in front of the body so the model does not cover it
        Vec3 center = victim.getPosition(partial).add(0, victim.getBbHeight() * 0.55, 0)
                .subtract(look.scale(victim.getBbWidth() * 0.9));
        double grow = 1 + Math.max(0, 200 - since) / 200.0;
        double half = Settings.get("square_size") * 0.5 * grow;
        double angle = since / 500.0;
        Vec3 x = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
        Vec3 y = up.scale(Math.cos(angle)).subtract(side.scale(Math.sin(angle)));
        int alpha = (int) (255 * Math.min(1.0, (total - since) / 300.0));
        int color = alpha << 24 | (Draw.ACCENT & 0xFFFFFF);
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                Vec3 corner = center.add(x.scale(sx * half)).add(y.scale(sy * half));
                Gizmos.line(corner, corner.subtract(x.scale(sx * half * 0.6)), color, 6f);
                Gizmos.line(corner, corner.subtract(y.scale(sy * half * 0.6)), color, 6f);
            }
        }
    }

    /** Softly glowing rainbow hat or halo: a wide faint line under a thin bright one. */
    private static void friend(LivingEntity e, float partial) {
        Vec3 base = e.getPosition(partial);
        double head = base.y + e.getBbHeight();
        int style = (int) Settings.get("friend_style");
        float time = System.currentTimeMillis() % 100000 / 1000f * Settings.get("friend_speed") * 0.3f;
        int glow = (int) (Settings.get("friend_glow") * 160) << 24;
        for (int i = 0; i < 36; i++) {
            double a = Math.PI * 2 * i / 36;
            double b = Math.PI * 2 * (i + 1) / 36;
            int rgb = net.minecraft.util.Mth.hsvToRgb((i / 36f + time) % 1f, 0.6f, 1f) & 0xFFFFFF;
            if (style != 1) {
                Vec3 rim = new Vec3(base.x + Math.cos(a) * 0.6, head + 0.02, base.z + Math.sin(a) * 0.6);
                Vec3 next = new Vec3(base.x + Math.cos(b) * 0.6, head + 0.02, base.z + Math.sin(b) * 0.6);
                Gizmos.line(rim, next, glow | rgb, 10f);
                Gizmos.line(rim, next, 0xD0000000 | rgb, 3f);
                Gizmos.line(rim, new Vec3(base.x, head + 0.3, base.z), 0x80000000 | rgb, 2.5f);
            }
            if (style != 0) {
                double y = head + (style == 2 ? 0.55 : 0.4);
                Vec3 from = new Vec3(base.x + Math.cos(a) * 0.35, y, base.z + Math.sin(a) * 0.35);
                Vec3 to = new Vec3(base.x + Math.cos(b) * 0.35, y, base.z + Math.sin(b) * 0.35);
                Gizmos.line(from, to, glow | rgb, 12f);
                Gizmos.line(from, to, 0xF0000000 | rgb, 4f);
            }
        }
    }

    private static void edges(GuiGraphics g, int rgb, float strength, int size) {
        int w = g.guiWidth();
        int h = g.guiHeight();
        for (int i = 0; i < size; i++) {
            float k = 1f - (float) i / size;
            int color = (int) (strength * k * k * 255) << 24 | rgb;
            g.fill(i, i, w - i, i + 1, color);
            g.fill(i, h - i - 1, w - i, h - i, color);
            g.fill(i, i + 1, i + 1, h - i - 1, color);
            g.fill(w - i - 1, i + 1, w - i, h - i - 1, color);
        }
    }

    static void overlay(GuiGraphics g, Minecraft mc) {
        int w = g.guiWidth();
        int h = g.guiHeight();
        int rgb = Draw.ACCENT & 0xFFFFFF;
        float tint = Anim.get("v.tint", Config.get("color_tint") ? 1f : 0f, 0f);
        if (tint > 0.01f) g.fill(0, 0, w, h, (int) (32 * tint) << 24 | rgb);
        float vignette = Anim.get("v.vignette", Config.get("vignette") ? 1f : 0f, 0f);
        if (vignette > 0.01f) edges(g, rgb, 0.45f * vignette, 24);
        if (Config.get("damage_flash") && mc.player.hurtTime > 0) edges(g, 0xE02020, mc.player.hurtTime / 16f, 24);
        int bar = Math.round(Anim.get("v.bars", Config.get("cinematic") ? h * 0.1f : 0f, 0f));
        if (bar > 0) {
            g.fill(0, 0, w, bar, 0xFF000000);
            g.fill(0, h - bar, w, h, 0xFF000000);
        }
        long since = System.currentTimeMillis() - victimTime;
        if (Config.get("hit_marker") && since < 300) {
            int color = (int) (255 * (1 - since / 300f)) << 24 | 0xFFFFFF;
            int spread = 4 + (int) (since / 60);
            for (int i = 0; i < 4; i++) {
                int d = spread + i;
                g.fill(w / 2 - d, h / 2 - d, w / 2 - d + 1, h / 2 - d + 1, color);
                g.fill(w / 2 + d, h / 2 - d, w / 2 + d + 1, h / 2 - d + 1, color);
                g.fill(w / 2 - d, h / 2 + d, w / 2 - d + 1, h / 2 + d + 1, color);
                g.fill(w / 2 + d, h / 2 + d, w / 2 + d + 1, h / 2 + d + 1, color);
            }
        }
    }
}
