package com.asxar.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.ParticlesMode;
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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

import java.util.concurrent.ThreadLocalRandom;

public class AsxarClient implements ClientModInitializer {
    private boolean rightShiftWasPressed = false;
    private long nextAttackTimeMs = 0L;
    private int sprintPauseTicks = 0;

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

        // Optimized FPS Booster: barcha ortiqcha animatsiya/bulut/soyalarni o'chirish
        if (AsxarConfig.optimizedEnabled) {
            client.options.getEntityShadows().setValue(false);
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            client.options.getBobView().setValue(false);
            client.options.getBiomeBlendRadius().setValue(0);
        }

        if (AsxarConfig.fullBrightEnabled) {
            client.options.getGamma().setValue(1.0);
        }

        if (client.currentScreen != null) {
            return;
        }

        // AutoSprint + Zarba paytida sekinlashish (Sprint Reset / Crit Sync)
        if (sprintPauseTicks > 0) {
            sprintPauseTicks--;
            client.player.setSprinting(false);
        } else if (AsxarConfig.autoSprintEnabled
                && client.options.forwardKey.isPressed()
                && !client.player.isSneaking()
                && !client.player.horizontalCollision) {
            client.player.setSprinting(true);
        }

        // TriggerBot (Free vs Premium aniqlik, Smart Crit, AutoSprint Sync)
        if (AsxarConfig.triggerBotEnabled && client.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            double effectiveRange = AsxarConfig.isPremium
                    ? Math.max(AsxarConfig.triggerRange, AsxarConfig.reachEnabled ? AsxarConfig.reachDistance : 0)
                    : Math.min(3.05, AsxarConfig.triggerRange);

            if (target instanceof LivingEntity living
                    && living.isAlive()
                    && living != client.player
                    && client.player.distanceTo(living) <= effectiveRange) {

                lastTarget = living;
                lastTargetTimeMs = System.currentTimeMillis();

                boolean onGround = client.player.isOnGround();
                boolean isFalling = !onGround
                        && client.player.fallDistance > 0.06f
                        && client.player.getVelocity().y < -0.04;

                boolean waitingForFall = AsxarConfig.triggerSmartCrit
                        && (!onGround || client.options.jumpKey.isPressed())
                        && !isFalling;

                boolean critBlocked = AsxarConfig.triggerCritOnly && !isFalling;

                if (!waitingForFall && !critBlocked) {
                    boolean readyToStrike = false;

                    if (!AsxarConfig.triggerSpamMode) {
                        float reqCooldown = AsxarConfig.isPremium ? (float) AsxarConfig.triggerTiming : 0.98f;
                        if (client.player.getAttackCooldownProgress(0.5f) >= reqCooldown) {
                            readyToStrike = true;
                        }
                    } else {
                        long now = System.currentTimeMillis();
                        if (now >= nextAttackTimeMs) {
                            int min = AsxarConfig.isPremium ? Math.min(AsxarConfig.triggerMinCps, AsxarConfig.triggerMaxCps) : 5;
                            int max = AsxarConfig.isPremium ? Math.max(AsxarConfig.triggerMinCps, AsxarConfig.triggerMaxCps) : 8;
                            int cps = ThreadLocalRandom.current().nextInt(min, max + 1);
                            nextAttackTimeMs = now + (1000L / Math.max(1, cps));
                            readyToStrike = true;
                        }
                    }

                    if (readyToStrike) {
                        // Free versiyada biroz kuchsizroq (22% ehtimol bilan sekin/noaniq)
                        if (!AsxarConfig.isPremium && ThreadLocalRandom.current().nextInt(100) < 22) {
                            client.player.swingHand(Hand.MAIN_HAND);
                            return;
                        }

                        // AutoSprint yoniq bo'lganda urishdan oldin sprintni o'chirish -> haqiqiy krit va W-tap!
                        if (AsxarConfig.triggerSprintReset && (AsxarConfig.autoSprintEnabled || isFalling)) {
                            client.player.setSprinting(false);
                            sprintPauseTicks = 3;
                        }

                        client.interactionManager.attackEntity(client.player, living);
                        client.player.swingHand(Hand.MAIN_HAND);
                    }
                }
            }
        }
    }

    private void onWorldRender(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Vec3d camPos = context.camera().getPos();
        float tickDelta = context.tickDelta();
        MatrixStack matrices = context.matrixStack();

        int accent = AsxarConfig.accentColor;
        float ar = ((accent >> 16) & 0xFF) / 255.0f;
        float ag = ((accent >> 8) & 0xFF) / 255.0f;
        float ab = (accent & 0xFF) / 255.0f;

        matrices.push();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        // 1. PlayerESP (Odamlarni devor ortidan ko'rsatish)
        if (AsxarConfig.playerEspEnabled) {
            for (PlayerEntity player : client.world.getPlayers()) {
                if (player == client.player || !player.isAlive()) continue;
                double px = MathHelper.lerp(tickDelta, player.prevX, player.getX()) - camPos.x;
                double py = MathHelper.lerp(tickDelta, player.prevY, player.getY()) - camPos.y;
                double pz = MathHelper.lerp(tickDelta, player.prevZ, player.getZ()) - camPos.z;
                Box box = player.getBoundingBox().offset(-player.getX() + px, -player.getY() + py, -player.getZ() + pz);
                AsxarRenderUtil.draw3DBox(matrices, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, ar, ag, ab, 0.9f);
            }
        }

        // 2. ChestESP (Sandiqlarni devor ortidan ko'rsatish - Premium)
        if (AsxarConfig.isPremium && AsxarConfig.chestEspEnabled) {
            int pChunkX = client.player.getChunkPos().x;
            int pChunkZ = client.player.getChunkPos().z;
            for (int cx = pChunkX - 3; cx <= pChunkX + 3; cx++) {
                for (int cz = pChunkZ - 3; cz <= pChunkZ + 3; cz++) {
                    WorldChunk chunk = client.world.getChunkManager().getWorldChunk(cx, cz);
                    if (chunk == null) continue;
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        if (be instanceof ChestBlockEntity || be instanceof EnderChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity) {
                            BlockPos pos = be.getPos();
                            double bx = pos.getX() - camPos.x;
                            double by = pos.getY() - camPos.y;
                            double bz = pos.getZ() - camPos.z;
                            float r = be instanceof EnderChestBlockEntity ? 0.65f : 0.96f;
                            float g = be instanceof EnderChestBlockEntity ? 0.30f : 0.65f;
                            float b = be instanceof EnderChestBlockEntity ? 0.95f : 0.08f;
                            AsxarRenderUtil.draw3DBox(matrices, bx + 0.06, by, bz + 0.06, bx + 0.94, by + 0.88, bz + 0.94, r, g, b, 0.92f);
                        }
                    }
                }
            }
        }

        // 3. TargetVisuals 3D Halo Ring
        if (AsxarConfig.targetVisualsEnabled) {
            LivingEntity renderTarget = null;
            if (client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity living && living.isAlive()) {
                renderTarget = living;
            } else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastTargetTimeMs < 2500L) {
                renderTarget = lastTarget;
            }
            if (renderTarget != null) {
                double tx = MathHelper.lerp(tickDelta, renderTarget.prevX, renderTarget.getX()) - camPos.x;
                double ty = MathHelper.lerp(tickDelta, renderTarget.prevY, renderTarget.getY()) - camPos.y;
                double tz = MathHelper.lerp(tickDelta, renderTarget.prevZ, renderTarget.getZ()) - camPos.z;
                double wave = Math.sin(System.currentTimeMillis() * 0.004) * 0.5 + 0.5;
                double ringY = ty + 0.1 + wave * (renderTarget.getHeight() - 0.15);

                Matrix4f mat = matrices.peek().getPositionMatrix();
                BufferBuilder buffer = Tessellator.getInstance().getBuffer();
                buffer.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
                int segments = 42;
                double radius = Math.max(0.55, renderTarget.getWidth() * 0.9);
                for (int i = 0; i < segments; i++) {
                    double a1 = (i * Math.PI * 2.0) / segments;
                    double a2 = ((i + 1) * Math.PI * 2.0) / segments;
                    buffer.vertex(mat, (float) (tx + Math.cos(a1) * radius), (float) ringY, (float) (tz + Math.sin(a1) * radius)).color(ar, ag, ab, 0.95f).next();
                    buffer.vertex(mat, (float) (tx + Math.cos(a2) * radius), (float) ringY, (float) (tz + Math.sin(a2) * radius)).color(ar, ag, ab, 0.95f).next();
                }
                BufferRenderer.drawWithGlobalProgram(buffer.end());
            }
        }

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private void onHudRender(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int accent = AsxarConfig.accentColor;

        // Chap yuqorida chiroyli vektor ASXAR Logotipi va FPS
        if (AsxarConfig.hudEnabled) {
            String tier = AsxarConfig.isPremium ? "PRO" : "FREE";
            String logoText = String.format("ASXAR · %s · %d FPS", tier, client.getCurrentFps());
            int logoW = client.textRenderer.getWidth(logoText) + 28;
            AsxarRenderUtil.drawSmoothRoundedRect(context, 8, 8, logoW, 20, 6, 0xD90B0E14);
            AsxarRenderUtil.drawSmoothRoundedOutline(context, 8, 8, logoW, 20, 6, accent);
            // Emblem circle
            AsxarRenderUtil.drawSmoothRoundedRect(context, 13, 12, 12, 12, 4, accent);
            context.drawTextWithShadow(client.textRenderer, "A", 16, 14, 0xFF0B0D11);
            context.drawTextWithShadow(client.textRenderer, logoText, 29, 14, 0xFFFFFFFF);

            int y = 8;
            int sw = client.getWindow().getScaledWidth();
            String[] active = {
                    AsxarConfig.triggerBotEnabled ? String.format("TriggerBot [%.1f]", AsxarConfig.triggerRange) : null,
                    AsxarConfig.autoSprintEnabled ? "AutoSprint" : null,
                    AsxarConfig.playerEspEnabled ? "PlayerESP" : null,
                    (AsxarConfig.isPremium && AsxarConfig.chestEspEnabled) ? "ChestESP" : null,
                    (AsxarConfig.isPremium && AsxarConfig.armorInfoEnabled) ? "ArmorInfo" : null,
                    (AsxarConfig.isPremium && AsxarConfig.aspectRatioEnabled) ? "AspectRatio" : null,
                    AsxarConfig.worldFogEnabled ? "WorldFog" : null,
                    AsxarConfig.optimizedEnabled ? "Optimized" : null,
                    AsxarConfig.fullBrightEnabled ? "FullBright" : null
            };
            for (String label : active) {
                if (label == null) continue;
                int w = client.textRenderer.getWidth(label) + 14;
                AsxarRenderUtil.drawSmoothRoundedRect(context, sw - w - 8, y, w, 15, 4, 0xCC0B0E14);
                AsxarRenderUtil.drawSmoothRoundedRect(context, sw - 11, y + 3, 2, 9, 1, accent);
                context.drawTextWithShadow(client.textRenderer, label, sw - w - 2, y + 4, 0xFFFFFFFF);
                y += 17;
            }
        }

        // Silliq zamonaviy TargetHUD (3-rasm uslubida + kiyim/qurol)
        if (AsxarConfig.targetHudEnabled
                && lastTarget != null
                && lastTarget.isAlive()
                && System.currentTimeMillis() - lastTargetTimeMs < 3500L) {
            int sw = client.getWindow().getScaledWidth();
            int sh = client.getWindow().getScaledHeight();
            int bx = sw / 2 + 16;
            int by = sh / 2 + 16;
            boolean showEquip = AsxarConfig.isPremium && AsxarConfig.armorInfoEnabled;
            int boxH = showEquip ? 54 : 38;
            int boxW = 148;

            AsxarRenderUtil.drawSmoothRoundedRect(context, bx, by, boxW, boxH, 8, 0xDE0B0E14);
            AsxarRenderUtil.drawSmoothRoundedOutline(context, bx, by, boxW, boxH, 8, 0x44FFFFFF);

            // Player skin boshi yoki icon
            if (lastTarget instanceof AbstractClientPlayerEntity acp) {
                PlayerSkinDrawer.draw(context, acp.getSkinTexture(), bx + 6, by + 6, 26);
            } else {
                AsxarRenderUtil.drawSmoothRoundedRect(context, bx + 6, by + 6, 26, 26, 5, accent);
                String init = lastTarget.getName().getString().substring(0, Math.min(2, lastTarget.getName().getString().length())).toUpperCase();
                context.drawTextWithShadow(client.textRenderer, init, bx + 13, by + 15, 0xFF0B0D11);
            }

            String name = lastTarget.getName().getString();
            if (name.length() > 13) name = name.substring(0, 13);
            context.drawTextWithShadow(client.textRenderer, name, bx + 38, by + 6, 0xFFFFFFFF);

            float hp = lastTarget.getHealth();
            float maxHp = Math.max(1f, lastTarget.getMaxHealth());
            String hpText = String.format("%.1f HP · %.1fm", hp, client.player.distanceTo(lastTarget));
            context.drawTextWithShadow(client.textRenderer, hpText, bx + 38, by + 16, 0xFFA1A1AA);

            // Silliq yashil jon chizig'i
            int barW = (int) (102 * Math.min(1f, hp / maxHp));
            AsxarRenderUtil.drawSmoothRoundedRect(context, bx + 38, by + 27, 102, 5, 2.5f, 0xFF1F2937);
            if (barW > 3) {
                AsxarRenderUtil.drawSmoothRoundedRect(context, bx + 38, by + 27, barW, 5, 2.5f, 0xFF22C55E);
            }

            // Kiyim va qo'ldagi buyumlar (ArmorInfo)
            if (showEquip) {
                int ix = bx + 6;
                int iy = by + 35;
                ItemStack hand = lastTarget.getMainHandStack();
                if (!hand.isEmpty()) {
                    context.drawItem(hand, ix, iy);
                    ix += 18;
                }
                for (ItemStack armor : lastTarget.getArmorItems()) {
                    if (!armor.isEmpty()) {
                        context.drawItem(armor, ix, iy);
                        ix += 18;
                    }
                }
            }
        }
    }
}
