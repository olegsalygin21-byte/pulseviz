package com.example.breadvisuals;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.OptionInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.core.particles.ParticleTypes;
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

    private static boolean dead;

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

    private static final String[] SOUNDS = {"entity.experience_orb.pickup", "block.note_block.bell",
            "entity.player.attack.crit", "block.anvil.land", "entity.generic.eat", "block.bubble_column.bubble_pop"};

    static void playHitSound(Minecraft mc) {
        if (mc.player == null) return;
        String id = SOUNDS[Config.option("hit_sound") % SOUNDS.length];
        mc.player.playSound(SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace(id)), Settings.get("volume"), Settings.get("pitch"));
    }

    private static <T> void override(OptionInstance<T> option, String id, T value, Function<String, T> parse) {
        String saved = Config.SAVED.get(id);
        if (Config.get(id)) {
            if (saved == null) {
                Config.SAVED.put(id, String.valueOf(option.get()));
                option.set(value);
                Config.save();
            }
        } else if (saved != null) {
            option.set(parse.apply(saved));
            Config.SAVED.remove(id);
            Config.save();
        }
    }

    private static void overrides(Minecraft mc) {
        override(mc.options.damageTiltStrength(), "no_hurt_cam", 0.0, Double::parseDouble);
        override(mc.options.fovEffectScale(), "static_fov", 0.0, Double::parseDouble);
        override(mc.options.autoJump(), "auto_jump", true, Boolean::parseBoolean);
        override(mc.options.showSubtitles(), "subtitles", true, Boolean::parseBoolean);
        override(mc.options.entityShadows(), "no_shadows", false, Boolean::parseBoolean);
        override(mc.options.cloudStatus(), "no_clouds", CloudStatus.OFF, saved -> {
            for (CloudStatus c : CloudStatus.values()) {
                if (String.valueOf(c).equals(saved)) return c;
            }
            return CloudStatus.FANCY;
        });
        override(mc.options.bobView(), "no_bobbing", false, Boolean::parseBoolean);
        if (Config.get("smooth_camera")) {
            mc.options.smoothCamera = true;
            smoothing = true;
        } else if (smoothing) {
            mc.options.smoothCamera = false;
            smoothing = false;
        }
    }

    private static boolean smoothing;

    static void zoom(Minecraft mc, boolean held) {
        if (held && Config.get("zoom") && mc.screen == null) {
            if (savedFov < 0) savedFov = mc.options.fov().get();
            mc.options.fov().set((int) Settings.get("zoom_fov"));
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
            for (int i = 0; i < (int) Settings.get("jump_count"); i++) {
                double a = Math.PI * 2 * i / (int) Settings.get("jump_count");
                mc.level.addParticle(ParticleTypes.END_ROD, player.getX(), player.yo + 0.1, player.getZ(),
                        Math.cos(a) * Settings.get("jump_speed"), 0, Math.sin(a) * Settings.get("jump_speed"));
            }
        }
        wasOnGround = player.onGround();

        boolean attack = mc.options.keyAttack.isDown();
        if (attack && !attackHeld && mc.screen == null && mc.crosshairPickEntity instanceof LivingEntity hit) {
            Visuals.hit(hit);
            Info.combo = System.currentTimeMillis() - Info.lastHit < 3000 ? Info.combo + 1 : 1;
            Info.lastHit = System.currentTimeMillis();
            Info.reach = player.getEyePosition().distanceTo(hit.getBoundingBox().getCenter());
        }
        if (attack && !attackHeld && mc.screen == null && mc.crosshairPickEntity instanceof LivingEntity t) {
            if (Config.get("hit_particles")) {
                for (int i = 0; i < (int) Settings.get("hit_count"); i++) {
                    mc.level.addParticle(ParticleTypes.ENCHANTED_HIT, t.getRandomX(0.6), t.getRandomY(),
                            t.getRandomZ(0.6), 0, 0.1, 0);
                }
            }
            if (Config.get("fx_hit")) {
                Packs.burst(mc, "fx_hit", t.getX(), t.getY() + t.getBbHeight() / 2, t.getZ(), 14, 0.2);
            }
            if (Config.get("hit_sound")) playHitSound(mc);
            if (Config.get("hit_bubble")) {
                for (int i = 0; i < 40; i++) {
                    double yaw = Math.PI * 2 * (i % 10) / 10;
                    double pitch = Math.PI * (i / 10 + 0.5) / 4;
                    mc.level.addParticle(ParticleTypes.END_ROD, t.getX(), t.getY() + t.getBbHeight() / 2, t.getZ(),
                            Math.sin(pitch) * Math.cos(yaw) * 0.15, Math.cos(pitch) * 0.15,
                            Math.sin(pitch) * Math.sin(yaw) * 0.15);
                }
            }
        }
        attackHeld = attack;

        if (Config.get("trail") && speed > 1) {
            mc.level.addParticle(ParticleTypes.END_ROD, player.getX(), player.getY() + 0.1, player.getZ(), 0, 0, 0);
        }

        if (Config.get("fx_trail") && speed > 1) {
            mc.level.addParticle(Packs.particle("fx_trail"), player.getX(), player.getY() + 0.2, player.getZ(), 0, 0.02, 0);
        }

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

        overrides(mc);
        effects(mc);
        Visuals.tick(mc);
        trackPickups(mc);
        if (Config.get("auto_respawn") && mc.screen instanceof DeathScreen && mc.player.isDeadOrDying()) {
            mc.player.respawn();
            mc.setScreen(null);
        }

        boolean isDead = mc.player.isDeadOrDying();
        if (isDead) {
            BlockPos here = mc.player.blockPosition();
            if (Config.get("death_chat") && !dead) {
                mc.player.displayClientMessage(Component.literal(
                        "Ты умер: " + here.getX() + " " + here.getY() + " " + here.getZ()), false);
            }
            deathPos = here;
            deathDimension = mc.level.dimension();
        }

        dead = isDead;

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
