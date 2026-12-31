package com.example.breadvisuals.mixin;

import com.example.breadvisuals.Hands;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Moves the first person hands. The changes are made after pushPose, so the game undoes them itself. */
@Mixin(ItemInHandRenderer.class)
public class ItemInHandMixin {
    @Unique private PoseStack bread$pose;
    @Unique private InteractionHand bread$hand;

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true)
    private PoseStack bread$keepPose(PoseStack pose) {
        bread$pose = pose;
        return pose;
    }

    @ModifyVariable(method = "renderArmWithItem", at = @At("HEAD"), argsOnly = true)
    private InteractionHand bread$keepHand(InteractionHand hand) {
        bread$hand = hand;
        return hand;
    }

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", ordinal = 0, shift = At.Shift.AFTER))
    private void bread$transform(CallbackInfo ci) {
        if (bread$pose != null) Hands.apply(bread$pose, bread$hand == InteractionHand.MAIN_HAND);
    }
}
