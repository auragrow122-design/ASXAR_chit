package com.asxar.client.mixin;

import com.asxar.client.AsxarConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void onProjectionMatrix(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (!AsxarConfig.isPremium || !AsxarConfig.aspectRatioEnabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getWindow() == null) return;
        float h = Math.max(1.0f, (float) mc.getWindow().getFramebufferHeight());
        float winAspect = (float) mc.getWindow().getFramebufferWidth() / h;
        Matrix4f mat = cir.getReturnValue();
        mat.m00(mat.m00() * (winAspect / AsxarConfig.aspectRatioValue));
        cir.setReturnValue(mat);
    }
}
