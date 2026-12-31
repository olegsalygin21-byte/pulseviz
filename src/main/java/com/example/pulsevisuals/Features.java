package com.example.pulsevisuals;

import net.minecraft.client.Minecraft;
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

    private Features() {}

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;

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
