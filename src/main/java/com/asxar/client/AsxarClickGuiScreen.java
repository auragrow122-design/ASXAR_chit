package com.asxar.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class AsxarClickGuiScreen extends Screen {
    // 5-ustunli zamonaviy menyu (2-rasm uslubida): Combat, Movement, Visual, Player, Misc
    private int activeSlider = 0; // 1=range, 2=timing, 3=minCps, 4=maxCps, 5=fogDist, 6=reach
    private boolean expandedTrigger = false;
    private boolean expandedFog = false;
    private boolean expandedAspect = false;
    private boolean expandedReach = false;

    private boolean showPremiumInput = false;
    private String passwordBuffer = "";
    private boolean passwordWrong = false;

    private static final String[] LANG_CODES = {"O'ZB", "RUS", "ENG"};
    private static final String[][] COL_TITLES = {
            {"Combat", "Movement", "Visual", "Player", "Misc"},
            {"Бой", "Движение", "Визуалы", "Игрок", "Клиент"},
            {"Combat", "Movement", "Visual", "Player", "Misc"}
    };

    private static final int[] FOG_PRESETS = {0x7C3AED, 0x06B6D4, 0x10B981, 0xEF4444, 0xF59E0B, 0x1E293B};
    private static final float[] ASPECT_PRESETS = {1.3333f, 1.25f, 1.6f, 1.0f, 1.7777f};
    private static final String[] ASPECT_LABELS = {"4:3", "5:4", "16:10", "1:1", "16:9"};

    public AsxarClickGuiScreen() {
        super(Text.literal("ASXAR ClickGUI"));
    }

    private int guiW() {
        return Math.min(620, this.width - 20);
    }

    private int guiH() {
        return Math.min(315, this.height - 20);
    }

    private int guiX() {
        return (this.width - guiW()) / 2;
    }

    private int guiY() {
        return (this.height - guiH()) / 2;
    }

    private String tr(String uz, String ru, String en) {
        if (AsxarConfig.language == 1) return ru;
        if (AsxarConfig.language == 2) return en;
        return uz;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int gx = guiX();
        int gy = guiY();
        int gw = guiW();
        int gh = guiH();
        int accent = AsxarConfig.accentColor;
        int lang = MathHelper.clamp(AsxarConfig.language, 0, 2);

        // Top Bar
        AsxarRenderUtil.drawSmoothRoundedRect(context, gx, gy, gw, 28, 7, 0xEB0E1118);
        AsxarRenderUtil.drawSmoothRoundedOutline(context, gx, gy, gw, 28, 7, 0x33FFFFFF);
        context.drawTextWithShadow(this.textRenderer, "ASXAR 1.20.1", gx + 10, gy + 10, accent);

        // Premium Badge / Unlock Button
        String premText = AsxarConfig.isPremium ? "PREMIUM" : "FREE [Unlock]";
        int premColor = AsxarConfig.isPremium ? 0xFFF59E0B : 0xFF3F3F46;
        int premW = this.textRenderer.getWidth(premText) + 14;
        int premX = gx + 96;
        AsxarRenderUtil.drawSmoothRoundedRect(context, premX, gy + 5, premW, 18, 5, premColor);
        context.drawTextWithShadow(this.textRenderer, premText, premX + 7, gy + 10, AsxarConfig.isPremium ? 0xFF0B0D11 : 0xFFFBBF24);

        // Language Switcher: O'ZB | RUS | ENG
        int langX = gx + gw - 128;
        for (int i = 0; i < 3; i++) {
            int bx = langX + i * 40;
            boolean sel = lang == i;
            AsxarRenderUtil.drawSmoothRoundedRect(context, bx, gy + 5, 36, 18, 5, sel ? accent : 0xFF1A1F2B);
            int tw = this.textRenderer.getWidth(LANG_CODES[i]);
            context.drawTextWithShadow(this.textRenderer, LANG_CODES[i], bx + (36 - tw) / 2, gy + 10, sel ? 0xFF0B0D11 : 0xFFE4E4E7);
        }

        // Premium Password Input Box
        if (showPremiumInput && !AsxarConfig.isPremium) {
            int px = gx + gw / 2 - 110;
            int py = gy + 32;
            AsxarRenderUtil.drawSmoothRoundedRect(context, px, py, 220, 24, 6, 0xF5111520);
            AsxarRenderUtil.drawSmoothRoundedOutline(context, px, py, 220, 24, 6, passwordWrong ? 0xFFEF4444 : 0xFFF59E0B);
            String mask = passwordBuffer.isEmpty()
                    ? tr("Parol kiriting + Enter...", "Пароль + Enter...", "Password + Enter...")
                    : "*".repeat(passwordBuffer.length());
            context.drawTextWithShadow(this.textRenderer, mask, px + 8, py + 8, passwordBuffer.isEmpty() ? 0xFF71717A : 0xFFFFFFFF);
        }

        // 5 Category Columns
        int colGap = 6;
        int colW = (gw - colGap * 4) / 5;
        int colY = gy + (showPremiumInput && !AsxarConfig.isPremium ? 62 : 34);
        int colH = gh - (colY - gy);

        for (int c = 0; c < 5; c++) {
            int cx = gx + c * (colW + colGap);
            AsxarRenderUtil.drawSmoothRoundedRect(context, cx, colY, colW, colH, 7, 0xE60E1118);
            AsxarRenderUtil.drawSmoothRoundedOutline(context, cx, colY, colW, colH, 7, 0x26FFFFFF);

            // Column Header
            AsxarRenderUtil.drawSmoothRoundedRect(context, cx + 2, colY + 2, colW - 4, 20, 5, 0xFF151923);
            String title = COL_TITLES[lang][c];
            int tw = this.textRenderer.getWidth(title);
            context.drawTextWithShadow(this.textRenderer, title, cx + (colW - tw) / 2, colY + 8, 0xFFFFFFFF);

            int my = colY + 26;
            if (c == 0) {
                my = drawModRow(context, cx + 4, my, colW - 8, "TriggerBot", AsxarConfig.triggerBotEnabled, false, accent, true);
                if (expandedTrigger) {
                    my = drawMiniSlider(context, cx + 4, my, colW - 8, "Range", String.format("%.1f", AsxarConfig.triggerRange), (AsxarConfig.triggerRange - 2.8) / 3.2, accent);
                    my = drawMiniToggle(context, cx + 4, my, colW - 8, tr("Aqlli Krit", "Умный крит", "SmartCrit"), AsxarConfig.triggerSmartCrit, accent);
                    my = drawMiniToggle(context, cx + 4, my, colW - 8, tr("SprintPause", "СтопСпринт", "SprintSync"), AsxarConfig.triggerSprintReset, accent);
                    my = drawMiniToggle(context, cx + 4, my, colW - 8, AsxarConfig.triggerSpamMode ? "Mode: CPS" : "Mode: 1.9", AsxarConfig.triggerSpamMode, accent);
                    if (!AsxarConfig.triggerSpamMode) {
                        my = drawMiniSlider(context, cx + 4, my, colW - 8, "Timing", Math.round(AsxarConfig.triggerTiming * 100) + "%", (AsxarConfig.triggerTiming - 0.80) / 0.20, accent);
                    } else {
                        my = drawMiniSlider(context, cx + 4, my, colW - 8, "MinCPS", String.valueOf(AsxarConfig.triggerMinCps), (AsxarConfig.triggerMinCps - 4) / 16.0, accent);
                        my = drawMiniSlider(context, cx + 4, my, colW - 8, "MaxCPS", String.valueOf(AsxarConfig.triggerMaxCps), (AsxarConfig.triggerMaxCps - 4) / 16.0, accent);
                    }
                }
                my = drawModRow(context, cx + 4, my, colW - 8, "Reach", AsxarConfig.reachEnabled, !AsxarConfig.isPremium, accent, true);
                if (expandedReach && AsxarConfig.isPremium) {
                    my = drawMiniSlider(context, cx + 4, my, colW - 8, "Dist", String.format("%.1f", AsxarConfig.reachDistance), (AsxarConfig.reachDistance - 3.0) / 3.0, accent);
                }
                drawModRow(context, cx + 4, my, colW - 8, "CritOnly", AsxarConfig.triggerCritOnly, false, accent, false);
            } else if (c == 1) {
                drawModRow(context, cx + 4, my, colW - 8, "AutoSprint", AsxarConfig.autoSprintEnabled, false, accent, false);
            } else if (c == 2) {
                my = drawModRow(context, cx + 4, my, colW - 8, "WorldFog", AsxarConfig.worldFogEnabled, false, accent, true);
                if (expandedFog) {
                    int sx = cx + 6;
                    for (int i = 0; i < FOG_PRESETS.length; i++) {
                        int sw = Math.max(10, (colW - 22) / FOG_PRESETS.length);
                        AsxarRenderUtil.drawSmoothRoundedRect(context, sx + i * (sw + 2), my, sw, 11, 3, 0xFF000000 | FOG_PRESETS[i]);
                        if (AsxarConfig.worldFogColor == FOG_PRESETS[i]) {
                            AsxarRenderUtil.drawSmoothRoundedOutline(context, sx + i * (sw + 2), my, sw, 11, 3, 0xFFFFFFFF);
                        }
                    }
                    my += 14;
                    my = drawMiniSlider(context, cx + 4, my, colW - 8, "Dist", AsxarConfig.worldFogDistance + "m", (AsxarConfig.worldFogDistance - 14.0) / 76.0, accent);
                }
                my = drawModRow(context, cx + 4, my, colW - 8, "TargetRing", AsxarConfig.targetVisualsEnabled, false, accent, false);
                my = drawModRow(context, cx + 4, my, colW - 8, "AspectRatio", AsxarConfig.aspectRatioEnabled, !AsxarConfig.isPremium, accent, true);
                if (expandedAspect && AsxarConfig.isPremium) {
                    for (int i = 0; i < ASPECT_PRESETS.length; i++) {
                        boolean sel = Math.abs(AsxarConfig.aspectRatioValue - ASPECT_PRESETS[i]) < 0.02f;
                        my = drawMiniToggle(context, cx + 4, my, colW - 8, ASPECT_LABELS[i], sel, accent);
                    }
                }
                drawModRow(context, cx + 4, my, colW - 8, "FullBright", AsxarConfig.fullBrightEnabled, false, accent, false);
            } else if (c == 3) {
                my = drawModRow(context, cx + 4, my, colW - 8, "PlayerESP", AsxarConfig.playerEspEnabled, false, accent, false);
                my = drawModRow(context, cx + 4, my, colW - 8, "ChestESP", AsxarConfig.chestEspEnabled, !AsxarConfig.isPremium, accent, false);
                drawModRow(context, cx + 4, my, colW - 8, "ArmorInfo", AsxarConfig.armorInfoEnabled, !AsxarConfig.isPremium, accent, false);
            } else {
                my = drawModRow(context, cx + 4, my, colW - 8, "Optimized", AsxarConfig.optimizedEnabled, false, accent, false);
                my = drawModRow(context, cx + 4, my, colW - 8, "TargetHUD", AsxarConfig.targetHudEnabled, false, accent, false);
                drawModRow(context, cx + 4, my, colW - 8, "ArrayList", AsxarConfig.hudEnabled, false, accent, false);
            }
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private int drawModRow(DrawContext ctx, int x, int y, int w, String name, boolean on, boolean locked, int accent, boolean hasExpand) {
        int bg = on ? accent : 0x00000000;
        if (on) {
            AsxarRenderUtil.drawSmoothRoundedRect(ctx, x, y, w, 17, 4, bg);
        }
        int textColor = locked ? 0xFFFBBF24 : (on ? 0xFF0B0D11 : 0xFFD4D4D8);
        ctx.drawTextWithShadow(this.textRenderer, name, x + 5, y + 5, textColor);
        String right = locked ? "PRO" : (hasExpand ? ">" : "");
        if (!right.isEmpty()) {
            int rw = this.textRenderer.getWidth(right);
            ctx.drawTextWithShadow(this.textRenderer, right, x + w - rw - 4, y + 5, textColor);
        }
        return y + 19;
    }

    private int drawMiniToggle(DrawContext ctx, int x, int y, int w, String label, boolean on, int accent) {
        AsxarRenderUtil.drawSmoothRoundedRect(ctx, x + 2, y, w - 4, 14, 3, on ? 0xFF1A2634 : 0xFF121620);
        ctx.drawTextWithShadow(this.textRenderer, label, x + 6, y + 3, on ? accent : 0xFFA1A1AA);
        return y + 16;
    }

    private int drawMiniSlider(DrawContext ctx, int x, int y, int w, String label, String val, double ratio, int accent) {
        double c = MathHelper.clamp(ratio, 0.0, 1.0);
        AsxarRenderUtil.drawSmoothRoundedRect(ctx, x + 2, y, w - 4, 17, 3, 0xFF10141E);
        ctx.drawTextWithShadow(this.textRenderer, label, x + 5, y + 2, 0xFFA1A1AA);
        int vw = this.textRenderer.getWidth(val);
        ctx.drawTextWithShadow(this.textRenderer, val, x + w - vw - 5, y + 2, accent);
        AsxarRenderUtil.drawSmoothRoundedRect(ctx, x + 5, y + 12, w - 10, 3, 1.5f, 0xFF27272A);
        AsxarRenderUtil.drawSmoothRoundedRect(ctx, x + 5, y + 12, Math.max(3, (int) ((w - 10) * c)), 3, 1.5f, accent);
        return y + 19;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int gx = guiX();
        int gy = guiY();
        int gw = guiW();
        int gh = guiH();

        // Premium button
        String premText = AsxarConfig.isPremium ? "PREMIUM" : "FREE [Unlock]";
        int premW = this.textRenderer.getWidth(premText) + 14;
        if (!AsxarConfig.isPremium && inBox(mouseX, mouseY, gx + 96, gy + 5, premW, 18)) {
            showPremiumInput = !showPremiumInput;
            passwordWrong = false;
            return true;
        }

        // Language buttons
        int langX = gx + gw - 128;
        for (int i = 0; i < 3; i++) {
            if (inBox(mouseX, mouseY, langX + i * 40, gy + 5, 36, 18)) {
                AsxarConfig.language = i;
                return true;
            }
        }

        int colGap = 6;
        int colW = (gw - colGap * 4) / 5;
        int colY = gy + (showPremiumInput && !AsxarConfig.isPremium ? 62 : 34);

        for (int c = 0; c < 5; c++) {
            int cx = gx + c * (colW + colGap);
            int my = colY + 26;
            if (c == 0) {
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    if (button == 1) expandedTrigger = !expandedTrigger;
                    else AsxarConfig.triggerBotEnabled = !AsxarConfig.triggerBotEnabled;
                    return true;
                }
                my += 19;
                if (expandedTrigger) {
                    if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                        activeSlider = 1;
                        updateSlider(mouseX, cx + 4, colW - 8);
                        return true;
                    }
                    my += 19;
                    if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 14)) {
                        AsxarConfig.triggerSmartCrit = !AsxarConfig.triggerSmartCrit;
                        return true;
                    }
                    my += 16;
                    if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 14)) {
                        AsxarConfig.triggerSprintReset = !AsxarConfig.triggerSprintReset;
                        return true;
                    }
                    my += 16;
                    if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 14)) {
                        AsxarConfig.triggerSpamMode = !AsxarConfig.triggerSpamMode;
                        return true;
                    }
                    my += 16;
                    if (!AsxarConfig.triggerSpamMode) {
                        if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                            activeSlider = 2;
                            updateSlider(mouseX, cx + 4, colW - 8);
                            return true;
                        }
                        my += 19;
                    } else {
                        if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                            activeSlider = 3;
                            updateSlider(mouseX, cx + 4, colW - 8);
                            return true;
                        }
                        my += 19;
                        if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                            activeSlider = 4;
                            updateSlider(mouseX, cx + 4, colW - 8);
                            return true;
                        }
                        my += 19;
                    }
                }
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    if (!AsxarConfig.isPremium) { showPremiumInput = true; return true; }
                    if (button == 1) expandedReach = !expandedReach;
                    else AsxarConfig.reachEnabled = !AsxarConfig.reachEnabled;
                    return true;
                }
                my += 19;
                if (expandedReach && AsxarConfig.isPremium) {
                    if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                        activeSlider = 6;
                        updateSlider(mouseX, cx + 4, colW - 8);
                        return true;
                    }
                    my += 19;
                }
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.triggerCritOnly = !AsxarConfig.triggerCritOnly;
                    return true;
                }
            } else if (c == 1) {
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.autoSprintEnabled = !AsxarConfig.autoSprintEnabled;
                    return true;
                }
            } else if (c == 2) {
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    if (button == 1) expandedFog = !expandedFog;
                    else AsxarConfig.worldFogEnabled = !AsxarConfig.worldFogEnabled;
                    return true;
                }
                my += 19;
                if (expandedFog) {
                    int sx = cx + 6;
                    for (int i = 0; i < FOG_PRESETS.length; i++) {
                        int sw = Math.max(10, (colW - 22) / FOG_PRESETS.length);
                        if (inBox(mouseX, mouseY, sx + i * (sw + 2), my, sw, 11)) {
                            AsxarConfig.worldFogColor = FOG_PRESETS[i];
                            return true;
                        }
                    }
                    my += 14;
                    if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                        activeSlider = 5;
                        updateSlider(mouseX, cx + 4, colW - 8);
                        return true;
                    }
                    my += 19;
                }
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.targetVisualsEnabled = !AsxarConfig.targetVisualsEnabled;
                    return true;
                }
                my += 19;
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    if (!AsxarConfig.isPremium) { showPremiumInput = true; return true; }
                    if (button == 1) expandedAspect = !expandedAspect;
                    else AsxarConfig.aspectRatioEnabled = !AsxarConfig.aspectRatioEnabled;
                    return true;
                }
                my += 19;
                if (expandedAspect && AsxarConfig.isPremium) {
                    for (int i = 0; i < ASPECT_PRESETS.length; i++) {
                        if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 14)) {
                            AsxarConfig.aspectRatioValue = ASPECT_PRESETS[i];
                            return true;
                        }
                        my += 16;
                    }
                }
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.fullBrightEnabled = !AsxarConfig.fullBrightEnabled;
                    return true;
                }
            } else if (c == 3) {
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.playerEspEnabled = !AsxarConfig.playerEspEnabled;
                    return true;
                }
                my += 19;
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    if (!AsxarConfig.isPremium) { showPremiumInput = true; return true; }
                    AsxarConfig.chestEspEnabled = !AsxarConfig.chestEspEnabled;
                    return true;
                }
                my += 19;
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    if (!AsxarConfig.isPremium) { showPremiumInput = true; return true; }
                    AsxarConfig.armorInfoEnabled = !AsxarConfig.armorInfoEnabled;
                    return true;
                }
            } else {
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.optimizedEnabled = !AsxarConfig.optimizedEnabled;
                    return true;
                }
                my += 19;
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.targetHudEnabled = !AsxarConfig.targetHudEnabled;
                    return true;
                }
                my += 19;
                if (inBox(mouseX, mouseY, cx + 4, my, colW - 8, 17)) {
                    AsxarConfig.hudEnabled = !AsxarConfig.hudEnabled;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void updateSlider(double mouseX, int x, int w) {
        double ratio = MathHelper.clamp((mouseX - (x + 5)) / (double) Math.max(1, w - 10), 0.0, 1.0);
        if (activeSlider == 1) {
            double maxR = AsxarConfig.isPremium ? 6.0 : 3.1;
            AsxarConfig.triggerRange = Math.round((2.8 + ratio * (maxR - 2.8)) * 10.0) / 10.0;
        } else if (activeSlider == 2) {
            AsxarConfig.triggerTiming = Math.round((0.80 + ratio * 0.20) * 100.0) / 100.0;
        } else if (activeSlider == 3) {
            AsxarConfig.triggerMinCps = Math.min(AsxarConfig.triggerMaxCps, 4 + (int) Math.round(ratio * 16));
        } else if (activeSlider == 4) {
            AsxarConfig.triggerMaxCps = Math.max(AsxarConfig.triggerMinCps, 4 + (int) Math.round(ratio * 16));
        } else if (activeSlider == 5) {
            AsxarConfig.worldFogDistance = 14 + (int) Math.round(ratio * 76);
        } else if (activeSlider == 6) {
            AsxarConfig.reachDistance = Math.round((3.0 + ratio * 3.0) * 10.0) / 10.0;
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (activeSlider != 0 && button == 0) {
            int colGap = 6;
            int colW = (guiW() - colGap * 4) / 5;
            int colIdx = activeSlider == 5 ? 2 : 0;
            int cx = guiX() + colIdx * (colW + colGap) + 4;
            updateSlider(mouseX, cx, colW - 8);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        activeSlider = 0;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (showPremiumInput && !AsxarConfig.isPremium && chr >= 32 && chr < 127) {
            passwordBuffer += chr;
            passwordWrong = false;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (showPremiumInput && !AsxarConfig.isPremium) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !passwordBuffer.isEmpty()) {
                passwordBuffer = passwordBuffer.substring(0, passwordBuffer.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                if (passwordBuffer.trim().equalsIgnoreCase("azamvaumar")) {
                    AsxarConfig.isPremium = true;
                    showPremiumInput = false;
                    passwordBuffer = "";
                    passwordWrong = false;
                } else {
                    passwordWrong = true;
                }
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean inBox(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
