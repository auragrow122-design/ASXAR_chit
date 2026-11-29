package com.asxar.client.mixin;

import com.asxar.client.AsxarConfig;
import com.asxar.client.AsxarRenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screen/Screen;render(Lnet/minecraft/client/gui/DrawContext;IIF)V"
            )
    )
    private void onBeforeWidgetsRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // Jonli vizual fon + ASXAR + Ismoilov Azam sarlavhasi
        AsxarRenderUtil.drawAnimatedTitleBackground(context, this.width, this.height, AsxarConfig.accentColor);

        int centerX = this.width / 2;
        int titleY = Math.max(28, this.height / 4 - 24);

        // Katta ASXAR yozuvi (2.5x masshtabda)
        context.getMatrices().push();
        context.getMatrices().translate(centerX, titleY, 0);
        context.getMatrices().scale(2.6f, 2.6f, 1.0f);
        int tw = this.textRenderer.getWidth("ASXAR");
        context.drawTextWithShadow(this.textRenderer, "ASXAR", -tw / 2, 0, AsxarConfig.accentColor);
        context.getMatrices().pop();

        // Pastda kichikroq chiroyli muallif yozuvi
        String author = "Ismoilov Azam";
        context.drawCenteredTextWithShadow(this.textRenderer, author, centerX, titleY + 28, 0xFFD4D4D8);
    }
}
