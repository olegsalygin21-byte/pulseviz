package com.example.breadvisuals.mixin;

import com.example.breadvisuals.Config;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Screen stretch (aspect ratio). */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void bread$stretch(CallbackInfoReturnable<Matrix4f> cir) {
        if (Config.get("stretch")) {
            cir.setReturnValue(new Matrix4f(cir.getReturnValue()).scaleLocal(Config.stretch(), 1f, 1f));
        }
    }
}
