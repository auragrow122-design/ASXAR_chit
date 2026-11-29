package com.asxar.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AsxarClickGuiScreen extends Screen {
    public AsxarClickGuiScreen() {
        super(Text.literal("ASXAR Menyu"));
    }

    @Override
    protected void init() {
        int panelX = this.width / 2 - 110;
        int y = this.height / 2 - 102;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("TriggerBot: " + (AsxarConfig.triggerBotEnabled ? "YOQILGAN" : "O'CHIRILGAN")),
                btn -> {
                    AsxarConfig.triggerBotEnabled = !AsxarConfig.triggerBotEnabled;
                    btn.setMessage(Text.literal("TriggerBot: " + (AsxarConfig.triggerBotEnabled ? "YOQILGAN" : "O'CHIRILGAN")));
                }
        ).dimensions(panelX, y, 220, 22).build());
        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(String.format("Trigger Masofa: %.1f m (+0.2)", AsxarConfig.triggerRange)),
                btn -> {
                    AsxarConfig.triggerRange += 0.2;
                    if (AsxarConfig.triggerRange > 6.0) AsxarConfig.triggerRange = 2.8;
                    btn.setMessage(Text.literal(String.format("Trigger Masofa: %.1f m (+0.2)", AsxarConfig.triggerRange)));
                }
        ).dimensions(panelX, y, 220, 22).build());
        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Zarba Rejimi: " + (AsxarConfig.triggerSpamMode ? "1.8 CPS" : "1.9 Crit")),
                btn -> {
                    AsxarConfig.triggerSpamMode = !AsxarConfig.triggerSpamMode;
                    btn.setMessage(Text.literal("Zarba Rejimi: " + (AsxarConfig.triggerSpamMode ? "1.8 CPS" : "1.9 Crit")));
                }
        ).dimensions(panelX, y, 220, 22).build());
        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Faqat Krit: " + (AsxarConfig.triggerCritOnly ? "HA" : "YO'Q")),
                btn -> {
                    AsxarConfig.triggerCritOnly = !AsxarConfig.triggerCritOnly;
                    btn.setMessage(Text.literal("Faqat Krit: " + (AsxarConfig.triggerCritOnly ? "HA" : "YO'Q")));
                }
        ).dimensions(panelX, y, 220, 22).build());
        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("AutoSprint: " + (AsxarConfig.autoSprintEnabled ? "YOQILGAN" : "O'CHIRILGAN")),
                btn -> {
                    AsxarConfig.autoSprintEnabled = !AsxarConfig.autoSprintEnabled;
                    btn.setMessage(Text.literal("AutoSprint: " + (AsxarConfig.autoSprintEnabled ? "YOQILGAN" : "O'CHIRILGAN")));
                }
        ).dimensions(panelX, y, 220, 22).build());
        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("TargetHUD: " + (AsxarConfig.targetHudEnabled ? "YOQILGAN" : "O'CHIRILGAN")),
                btn -> {
                    AsxarConfig.targetHudEnabled = !AsxarConfig.targetHudEnabled;
                    btn.setMessage(Text.literal("TargetHUD: " + (AsxarConfig.targetHudEnabled ? "YOQILGAN" : "O'CHIRILGAN")));
                }
        ).dimensions(panelX, y, 220, 22).build());
        y += 26;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("HUD Ro'yxat: " + (AsxarConfig.hudEnabled ? "YOQILGAN" : "O'CHIRILGAN")),
                btn -> {
                    AsxarConfig.hudEnabled = !AsxarConfig.hudEnabled;
                    btn.setMessage(Text.literal("HUD Ro'yxat: " + (AsxarConfig.hudEnabled ? "YOQILGAN" : "O'CHIRILGAN")));
                }
        ).dimensions(panelX, y, 220, 22).build());
        y += 30;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Yopish [O'ng Shift]"),
                btn -> this.close()
        ).dimensions(panelX, y, 220, 22).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int left = this.width / 2 - 124;
        int top = this.height / 2 - 130;
        context.fill(left, top, left + 248, top + 270, 0xD90B0D11);
        context.drawBorder(left, top, 248, 270, 0xFF10B981);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "ASXAR CLIENT — 1.20.1 FABRIC",
                this.width / 2,
                top + 10,
                0x10B981
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
