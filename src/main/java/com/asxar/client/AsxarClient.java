package com.asxar.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.concurrent.ThreadLocalRandom;

public class AsxarClient implements ClientModInitializer {
    private boolean rightShiftWasPressed = false;
    private long nextAttackTimeMs = 0L;
    private int groundHitStreak = 0;
    private int critHitStreak = 0;

    private LivingEntity lastTarget = null;
    private long lastTargetTimeMs = 0L;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        HudRenderCallback.EVENT.register(this::onHudRender);
        WorldRenderEvents.AFTER_ENTITIES.register(this::onWorldRender);
    }

    private void onTick(MinecraftClient client) {
        if (client.getWindow() == null) return;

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

        // FullBright
        if (AsxarConfig.fullBrightEnabled) {
            client.options.getGamma().setValue(1.0);
        }

        // AutoSprint
        if (AsxarConfig.autoSprintEnabled
                && client.options.forwardKey.isPressed()
                && !client.player.isSneaking()
                && !client.player.horizontalCollision) {
            client.player.setSprinting(true);
        }

        // TriggerBot (Smart Crit + Optimal Timing + Legit Miss)
        if (AsxarConfig.triggerBotEnabled && client.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            if (target instanceof LivingEntity living
                    && living.isAlive()
                    && living != client.player
                    && client.player.distanceTo(living) <= AsxarConfig.triggerRange) {

                lastTarget = living;
                lastTargetTimeMs = System.currentTimeMillis();

                boolean onGround = client.player.isOnGround();
                boolean isFalling = !onGround
                        && client.player.fallDistance > 0.06f
                        && client.player.getVelocity().y < -0.04;

                // Aqlli Krit: sakraganda faqat pastga tushayotganda urish!
                boolean waitingForFall = AsxarConfig.triggerSmartCrit
                        && (!onGround || client.options.jumpKey.isPressed())
                        && !isFalling;

                boolean critBlocked = AsxarConfig.triggerCritOnly && !isFalling;

                if (!waitingForFall && !critBlocked) {
                    boolean readyToStrike = false;

                    if (!AsxarConfig.triggerSpamMode) {
                        if (client.player.getAttackCooldownProgress(0.5f) >= (float) AsxarConfig.triggerTiming) {
                            readyToStrike = true;
                        }
                    } else {
                        long now = System.currentTimeMillis();
                        if (now >= nextAttackTimeMs) {
                            int min = Math.min(AsxarConfig.triggerMinCps, AsxarConfig.triggerMaxCps);
                            int max = Math.max(AsxarConfig.triggerMinCps, AsxarConfig.triggerMaxCps);
                            int cps = ThreadLocalRandom.current().nextInt(min, max + 1);
                            nextAttackTimeMs = now + (1000L / Math.max(1, cps));
                            readyToStrike = true;
                        }
                    }

                    if (readyToStrike) {
                        boolean doLegitMiss = false;
                        if (AsxarConfig.triggerLegitMiss) {
                            if (!isFalling && groundHitStreak >= 2) {
                                doLegitMiss = true;
                                groundHitStreak = 0;
                            } else if (isFalling && critHitStreak >= 3) {
                                doLegitMiss = true;
                                critHitStreak = 0;
                            }
                        }

                        if (doLegitMiss) {
                            // Odamlar bilmasligi uchun devorga / yon tomonga xato urib yuborish
                            float dir = ThreadLocalRandom.current().nextBoolean() ? 1.0f : -1.0f;
                            client.player.setYaw(client.player.getYaw() + dir * 7.5f);
                            client.player.swingHand(Hand.MAIN_HAND);
                        } else {
                            client.interactionManager.attackEntity(client.player, living);
                            client.player.swingHand(Hand.MAIN_HAND);
                            if (isFalling) {
                                critHitStreak++;
                                groundHitStreak = 0;
                            } else {
                                groundHitStreak++;
                                critHitStreak = 0;
                            }
                        }
                    }
                }
            }
        }
    }

    private void onWorldRender(WorldRenderContext context) {
        if (!AsxarConfig.targetVisualsEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        LivingEntity renderTarget = null;
        if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity living && living.isAlive()) {
            renderTarget = living;
        } else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastTargetTimeMs < 2500L) {
            renderTarget = lastTarget;
        }
        if (renderTarget == null) return;

        Vec3d camPos = context.camera().getPos();
        float tickDelta = context.tickDelta();
        double tx = net.minecraft.util.math.MathHelper.lerp(tickDelta, renderTarget.prevX, renderTarget.getX()) - camPos.x;
        double ty = net.minecraft.util.math.MathHelper.lerp(tickDelta, renderTarget.prevY, renderTarget.getY()) - camPos.y;
        double tz = net.minecraft.util.math.MathHelper.lerp(tickDelta, renderTarget.prevZ, renderTarget.getZ()) - camPos.z;

        double wave = Math.sin(System.currentTimeMillis() * 0.004) * 0.5 + 0.5;
        double ringY = ty + 0.1 + wave * (renderTarget.getHeight() - 0.15);

        int color = AsxarConfig.accentColor;
        float r = ((color >> 16) & 0xFF) / 255.0f;
        float g = ((color >> 8) & 0xFF) / 255.0f;
        float b = (color & 0xFF) / 255.0f;

        MatrixStack matrices = context.matrixStack();
        matrices.push();
        Matrix4f mat = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        int segments = 42;
        double radius = Math.max(0.55, renderTarget.getWidth() * 0.9);
        for (int i = 0; i < segments; i++) {
            double a1 = (i * Math.PI * 2.0) / segments;
            double a2 = ((i + 1) * Math.PI * 2.0) / segments;
            float x1 = (float) (tx + Math.cos(a1) * radius);
            float z1 = (float) (tz + Math.sin(a1) * radius);
            float x2 = (float) (tx + Math.cos(a2) * radius);
            float z2 = (float) (tz + Math.sin(a2) * radius);

            buffer.vertex(mat, x1, (float) ringY, z1).color(r, g, b, 0.95f).next();
            buffer.vertex(mat, x2, (float) ringY, z2).color(r, g, b, 0.95f).next();
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private void onHudRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int accent = AsxarConfig.accentColor;

        if (AsxarConfig.hudEnabled) {
            AsxarClickGuiScreen.drawRoundedRect(context, 6, 6, 94, 18, 5, 0xCC0C0F15);
            AsxarClickGuiScreen.drawRoundedOutline(context, 6, 6, 94, 18, 5, accent);
            context.drawTextWithShadow(client.textRenderer, "ASXAR 1.20.1", 12, 11, accent);

            int y = 8;
            int sw = client.getWindow().getScaledWidth();
            String[] active = buildActiveLabels();
            for (String label : active) {
                if (label == null) continue;
                int w = client.textRenderer.getWidth(label) + 12;
                AsxarClickGuiScreen.drawRoundedRect(context, sw - w - 6, y, w, 14, 4, 0xBF0C0F15);
                context.fill(sw - 8, y + 2, sw - 6, y + 12, accent);
                context.drawTextWithShadow(client.textRenderer, label, sw - w, y + 3, 0xFFFFFFFF);
                y += 16;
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
            AsxarClickGuiScreen.drawRoundedRect(context, bx, by, 132, 36, 7, 0xD90C0F15);
            AsxarClickGuiScreen.drawRoundedOutline(context, bx, by, 132, 36, 7, accent);

            String name = lastTarget.getName().getString();
            if (name.length() > 15) name = name.substring(0, 15);
            context.drawTextWithShadow(client.textRenderer, name, bx + 8, by + 6, 0xFFFFFFFF);

            float hp = lastTarget.getHealth();
            float maxHp = Math.max(1f, lastTarget.getMaxHealth());
            String hpText = String.format("%.1f HP · %.1fm", hp, client.player.distanceTo(lastTarget));
            context.drawTextWithShadow(client.textRenderer, hpText, bx + 8, by + 18, 0xFFA1A1AA);

            int barW = (int) (116 * Math.min(1f, hp / maxHp));
            AsxarClickGuiScreen.drawRoundedRect(context, bx + 8, by + 29, 116, 4, 2, 0xFF27272A);
            if (barW > 2) {
                AsxarClickGuiScreen.drawRoundedRect(context, bx + 8, by + 29, barW, 4, 2, accent);
            }
        }
    }

    private String[] buildActiveLabels() {
        return new String[]{
                AsxarConfig.triggerBotEnabled ? String.format("TriggerBot [%.1f]", AsxarConfig.triggerRange) : null,
                AsxarConfig.autoSprintEnabled ? "AutoSprint" : null,
                AsxarConfig.worldFogEnabled ? "WorldFog" : null,
                AsxarConfig.targetVisualsEnabled ? "TargetVisuals" : null,
                AsxarConfig.fullBrightEnabled ? "FullBright" : null
        };
    }
}
