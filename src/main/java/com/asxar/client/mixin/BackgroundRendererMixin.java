package com.asxar.client.mixin;

import com.asxar.client.AsxarConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private static void onRenderFogColor(
            Camera camera,
            float tickDelta,
            ClientWorld world,
            int viewDistance,
            float skyDarkness,
            CallbackInfo ci
    ) {
        if (!AsxarConfig.worldFogEnabled) return;
        float r = ((AsxarConfig.worldFogColor >> 16) & 0xFF) / 255.0f;
        float g = ((AsxarConfig.worldFogColor >> 8) & 0xFF) / 255.0f;
        float b = (AsxarConfig.worldFogColor & 0xFF) / 255.0f;
        RenderSystem.setShaderFogColor(r, g, b, 1.0f);
        RenderSystem.clearColor(r, g, b, 0.0f);
    }

    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void onApplyFogDistance(
            Camera camera,
            BackgroundRenderer.FogType fogType,
            float viewDistance,
            boolean thickFog,
            float tickDelta,
            CallbackInfo ci
    ) {
        if (!AsxarConfig.worldFogEnabled) return;
        float end = Math.max(8.0f, (float) AsxarConfig.worldFogDistance);
        float start = Math.max(0.0f, end * 0.16f);
        RenderSystem.setShaderFogStart(start);
        RenderSystem.setShaderFogEnd(end);
    }
}
