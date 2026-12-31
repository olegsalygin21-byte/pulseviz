package com.example.breadvisuals.mixin;

import com.example.breadvisuals.Packs;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Swaps the particles shown when a totem pops. */
@Mixin(ClientPacketListener.class)
public class TotemMixin {
    @Redirect(method = "handleEntityEvent", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V"))
    private void bread$totem(ParticleEngine engine, Entity entity, ParticleOptions particle, int lifetime) {
        engine.createTrackingEmitter(entity, Packs.totem(particle), lifetime);
    }
}
