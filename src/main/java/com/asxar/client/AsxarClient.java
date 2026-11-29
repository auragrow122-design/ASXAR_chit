package com.asxar.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import java.util.concurrent.ThreadLocalRandom;

public class AsxarClient implements ClientModInitializer {
    private boolean rightShiftWasPressed = false;
    private long nextAttackTimeMs = 0L;
    private LivingEntity lastTarget = null;
    private long lastTargetTimeMs = 0L;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register(this::onHudRender);
    }

    private void onTick(MinecraftClient client) {
        if (client.getWindow() == null) return;

        // O'ng Shift (Right Shift) bosilganda ASXAR menyusini ochish/yopish
        boolean rShiftDown = InputUtil.isKeyPressed(
                client.getWindow().getHandle(),
                GLFW.GLFW_KEY_RIGHT_SHIFT
        );
        if (rShiftDown && !rightShiftWasPressed) {
            if (client.currentScreen instanceof AsxarClickGuiScreen) {
                client.setScreen(null);
            } else if (client.currentScreen == null) {
                client.setScreen(new AsxarClickGuiScreen());
            }
        }
        rightShiftWasPressed = rShiftDown;

        if (client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }
        if (client.currentScreen != null) {
            return;
        }

        // AutoSprint
        if (AsxarConfig.autoSprintEnabled
                && client.options.forwardKey.isPressed()
                && !client.player.isSneaking()
                && !client.player.horizontalCollision) {
            client.player.setSprinting(true);
        }

        // TriggerBot
        if (AsxarConfig.triggerBotEnabled && client.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            if (target instanceof LivingEntity living
                    && living.isAlive()
                    && living != client.player
                    && client.player.distanceTo(living) <= AsxarConfig.triggerRange) {

                lastTarget = living;
                lastTargetTimeMs = System.currentTimeMillis();

                boolean critReady = !AsxarConfig.triggerCritOnly
                        || (!client.player.isOnGround() && client.player.fallDistance > 0.0f);

                if (critReady) {
                    if (!AsxarConfig.triggerSpamMode) {
                        if (client.player.getAttackCooldownProgress(0.5f) >= 0.92f) {
                            client.interactionManager.attackEntity(client.player, living);
                            client.player.swingHand(Hand.MAIN_HAND);
                        }
                    } else {
                        long now = System.currentTimeMillis();
                        if (now >= nextAttackTimeMs) {
                            int min = Math.min(AsxarConfig.triggerMinCps, AsxarConfig.triggerMaxCps);
                            int max = Math.max(AsxarConfig.triggerMinCps, AsxarConfig.triggerMaxCps);
                            int cps = ThreadLocalRandom.current().nextInt(min, max + 1);
                            nextAttackTimeMs = now + (1000L / Math.max(1, cps));
                            client.interactionManager.attackEntity(client.player, living);
                            client.player.swingHand(Hand.MAIN_HAND);
                        }
                    }
                }
            }
        }
    }

    private void onHudRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        if (AsxarConfig.hudEnabled) {
            context.drawTextWithShadow(client.textRenderer, "ASXAR 1.20.1", 8, 8, 0x10B981);

            int y = 8;
            int screenWidth = client.getWindow().getScaledWidth();
            if (AsxarConfig.triggerBotEnabled) {
                String label = String.format("TriggerBot [%.1f]", AsxarConfig.triggerRange);
                int w = client.textRenderer.getWidth(label);
                context.drawTextWithShadow(client.textRenderer, label, screenWidth - w - 8, y, 0xFFFFFF);
                y += 11;
            }
            if (AsxarConfig.autoSprintEnabled) {
                String label = "AutoSprint";
                int w = client.textRenderer.getWidth(label);
                context.drawTextWithShadow(client.textRenderer, label, screenWidth - w - 8, y, 0xFFFFFF);
            }
        }

        if (AsxarConfig.targetHudEnabled
                && lastTarget != null
                && lastTarget.isAlive()
                && System.currentTimeMillis() - lastTargetTimeMs < 3500L) {
            int sw = client.getWindow().getScaledWidth();
            int sh = client.getWindow().getScaledHeight();
            int bx = sw / 2 + 16;
            int by = sh / 2 + 16;
            context.fill(bx, by, bx + 124, by + 32, 0xCC0B0D11);
            context.drawBorder(bx, by, 124, 32, 0xFF10B981);
            String name = lastTarget.getName().getString();
            if (name.length() > 14) name = name.substring(0, 14);
            context.drawTextWithShadow(client.textRenderer, name, bx + 6, by + 5, 0xFFFFFF);
            float hp = lastTarget.getHealth();
            float maxHp = Math.max(1f, lastTarget.getMaxHealth());
            String hpText = String.format("%.1f HP", hp);
            context.drawTextWithShadow(client.textRenderer, hpText, bx + 6, by + 17, 0xA1A1AA);
            int barWidth = (int) (112 * Math.min(1f, hp / maxHp));
            context.fill(bx + 6, by + 27, bx + 118, by + 29, 0xFF27272A);
            context.fill(bx + 6, by + 27, bx + 6 + barWidth, by + 29, 0xFF10B981);
        }
    }
}
