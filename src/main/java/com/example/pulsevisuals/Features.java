package com.example.pulsevisuals;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

/** Logic that runs every client tick. */
public final class Features {
    static BlockPos deathPos;
    static ResourceKey<Level> deathDimension;
    static MobEffectInstance ownNightVision;
    private static boolean sprintHeld;

    static double speed;
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean clickHeld;
    private static boolean attackHeld;
    private static boolean wasOnGround = true;
    private static Map<String, Integer> lastItems;
    private static final ArrayDeque<Pickup> PICKUPS = new ArrayDeque<>();
    private static int savedFov = -1;

    private record Pickup(String text, long time) {}

    private Features() {}

    /** Called every frame so that quick clicks are not missed. */
    static void countClicks(Minecraft mc) {
        boolean down = mc.options.keyAttack.isDown();
        if (down && !clickHeld) CLICKS.add(System.currentTimeMillis());
        clickHeld = down;
    }

    static int cps() {
        long limit = System.currentTimeMillis() - 1000;
        while (!CLICKS.isEmpty() && CLICKS.peekFirst() < limit) CLICKS.removeFirst();
        return CLICKS.size();
    }

    static List<String> pickupLines() {
        long limit = System.currentTimeMillis() - 4000;
        while (!PICKUPS.isEmpty() && PICKUPS.peekFirst().time() < limit) PICKUPS.removeFirst();
        return PICKUPS.stream().map(Pickup::text).toList();
    }

    static void zoom(Minecraft mc, boolean held) {
        if (held && Config.get("zoom") && mc.screen == null) {
            if (savedFov < 0) savedFov = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (savedFov >= 0) {
            mc.options.fov().set(savedFov);
            savedFov = -1;
        }
    }

    private static void effects(Minecraft mc) {
        var player = mc.player;
        double dx = player.getX() - player.xo;
        double dz = player.getZ() - player.zo;
        speed = Math.sqrt(dx * dx + dz * dz) * 20;

        if (Config.get("jump_circles") && wasOnGround && !player.onGround() && player.getDeltaMovement().y > 0) {
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24;
                mc.level.addParticle(ParticleTypes.END_ROD, player.getX(), player.yo + 0.1, player.getZ(),
                        Math.cos(a) * 0.12, 0, Math.sin(a) * 0.12);
            }
        }
        wasOnGround = player.onGround();

        boolean attack = mc.options.keyAttack.isDown();
        if (attack && !attackHeld && mc.screen == null && mc.crosshairPickEntity instanceof LivingEntity t) {
            if (Config.get("hit_particles")) {
                for (int i = 0; i < 12; i++) {
                    mc.level.addParticle(ParticleTypes.ENCHANTED_HIT, t.getRandomX(0.6), t.getRandomY(),
                            t.getRandomZ(0.6), 0, 0.1, 0);
                }
            }
            if (Config.get("hit_sound")) player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.5f, 1.4f);
        }
        attackHeld = attack;

        if (Config.get("no_weather")) {
            mc.level.setRainLevel(0);
            mc.level.setThunderLevel(0);
        }
    }

    private static void trackPickups(Minecraft mc) {
        Map<String, Integer> now = new HashMap<>();
        var inventory = mc.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty()) now.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
        }
        if (lastItems != null && mc.screen == null) {
            now.forEach((name, count) -> {
                int gained = count - lastItems.getOrDefault(name, 0);
                if (gained > 0) PICKUPS.add(new Pickup("+" + gained + " " + name, System.currentTimeMillis()));
            });
            while (PICKUPS.size() > 5) PICKUPS.removeFirst();
        }
        lastItems = now;
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            lastItems = null;
            return;
        }

        effects(mc);
        trackPickups(mc);
        if (Config.get("auto_respawn") && mc.screen instanceof DeathScreen && mc.player.isDeadOrDying()) {
            mc.player.respawn();
            mc.setScreen(null);
        }

        if (mc.player.isDeadOrDying()) {
            deathPos = mc.player.blockPosition();
            deathDimension = mc.level.dimension();
        }

        MobEffectInstance current = mc.player.getEffect(MobEffects.NIGHT_VISION);
        if (Config.get("full_bright")) {
            if (current == null) {
                ownNightVision = new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false);
                mc.player.addEffect(ownNightVision);
            }
        } else if (current != null && current == ownNightVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            ownNightVision = null;
        }

        if (!mc.options.toggleSprint().get()) {
            if (Config.get("sprint") && mc.options.keyUp.isDown()) {
                mc.options.keySprint.setDown(true);
                sprintHeld = true;
            } else if (sprintHeld) {
                mc.options.keySprint.setDown(false);
                sprintHeld = false;
            }
        }
    }
}
