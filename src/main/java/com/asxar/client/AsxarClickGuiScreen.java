package com.asxar.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class AsxarClickGuiScreen extends Screen {
    // Active tab: 0 = Combat, 1 = Movement, 2 = Visuals, 3 = Client
    private int activeTab = 0;

    // Dragging state for sliders: 0=none, 1=range, 2=timing, 3=minCps, 4=maxCps, 5=fogDist
    private int activeSlider = 0;

    private static final String[] LANG_CODES = {"O'ZB", "RUS", "ENG"};
    private static final String[][] TAB_NAMES = {
            {"Jangovar", "Harakat", "Vizuallar", "Tizim"},
            {"Бой", "Движение", "Визуалы", "Клиент"},
            {"Combat", "Movement", "Visuals", "Client"}
    };

    private static final int[] FOG_PRESETS = {
            0x7C3AED, 0x06B6D4, 0x10B981, 0xEF4444, 0xF59E0B, 0x1E293B
    };

    private static final int[] ACCENT_PRESETS = {
            0xFF10B981, 0xFFEF4444, 0xFFF59E0B, 0xFF06B6D4
    };

    public AsxarClickGuiScreen() {
        super(Text.literal("ASXAR ClickGUI"));
    }

    private int winW() {
        return Math.min(460, this.width - 30);
    }

    private int winH() {
        return Math.min(310, this.height - 30);
    }

    private int winX() {
        return (this.width - winW()) / 2;
    }

    private int winY() {
        return (this.height - winH()) / 2;
    }

    private String tr(String uz, String ru, String en) {
        if (AsxarConfig.language == 1) return ru;
        if (AsxarConfig.language == 2) return en;
        return uz;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int wx = winX();
        int wy = winY();
        int ww = winW();
        int wh = winH();
        int accent = AsxarConfig.accentColor;

        // Outer rounded dark window
        drawRoundedRect(context, wx, wy, ww, wh, 10, 0xEB0C0F15);
        drawRoundedOutline(context, wx, wy, ww, wh, 10, 0x44FFFFFF);

        // Top Header Bar
        drawRoundedRect(context, wx + 8, wy + 8, ww - 16, 30, 7, 0xFF141822);
        context.drawTextWithShadow(this.textRenderer, "ASXAR", wx + 18, wy + 19, accent);
        context.drawTextWithShadow(this.textRenderer, "1.20.1", wx + 56, wy + 19, 0xFF9CA3AF);

        // Top-right Language Switcher: O'ZB | RUS | ENG
        int langStartX = wx + ww - 134;
        int langY = wy + 13;
        for (int i = 0; i < 3; i++) {
            int bx = langStartX + i * 40;
            boolean sel = AsxarConfig.language == i;
            drawRoundedRect(context, bx, langY, 36, 20, 5, sel ? accent : 0xFF1F2430);
            int tw = this.textRenderer.getWidth(LANG_CODES[i]);
            context.drawTextWithShadow(
                    this.textRenderer,
                    LANG_CODES[i],
                    bx + (36 - tw) / 2,
                    langY + 6,
                    sel ? 0xFF0B0D11 : 0xFFE4E4E7
            );
        }

        // Category Tabs Row
        int tabY = wy + 46;
        int tabGap = 6;
        int tabW = (ww - 16 - tabGap * 3) / 4;
        int lang = MathHelper.clamp(AsxarConfig.language, 0, 2);
        for (int i = 0; i < 4; i++) {
            int tx = wx + 8 + i * (tabW + tabGap);
            boolean sel = activeTab == i;
            drawRoundedRect(context, tx, tabY, tabW, 22, 6, sel ? accent : 0xFF161B26);
            String title = TAB_NAMES[lang][i];
            int tw = this.textRenderer.getWidth(title);
            context.drawTextWithShadow(
                    this.textRenderer,
                    title,
                    tx + (tabW - tw) / 2,
                    tabY + 7,
                    sel ? 0xFF0B0D11 : 0xFFD4D4D8
            );
        }

        // Content Area
        int cx = wx + 12;
        int cy = wy + 76;
        int cw = ww - 24;

        if (activeTab == 0) {
            renderCombatTab(context, cx, cy, cw, accent);
        } else if (activeTab == 1) {
            renderMovementTab(context, cx, cy, cw, accent);
        } else if (activeTab == 2) {
            renderVisualsTab(context, cx, cy, cw, accent);
        } else {
            renderClientTab(context, cx, cy, cw, accent);
        }

        // Bottom Hint
        String hint = tr(
                "O'ng Shift — Menyuni yopish",
                "Правый Shift — Закрыть меню",
                "Right Shift — Close Menu"
        );
        context.drawCenteredTextWithShadow(this.textRenderer, hint, wx + ww / 2, wy + wh - 16, 0xFF71717A);

        super.render(context, mouseX, mouseY, delta);
    }

    private void renderCombatTab(DrawContext context, int cx, int cy, int cw, int accent) {
        drawToggleCard(context, cx, cy, cw, "TriggerBot",
                tr("Aqlli krit va taymingli zarba", "Умный триггер с критами", "Smart crit & timing trigger"),
                AsxarConfig.triggerBotEnabled, accent);
        cy += 34;

        drawSliderRow(context, cx, cy, cw,
                tr("Masofa (Reach)", "Дистанция (Reach)", "Range (Reach)"),
                String.format("%.1f m", AsxarConfig.triggerRange),
                (AsxarConfig.triggerRange - 2.8) / (6.0 - 2.8), accent);
        cy += 28;

        drawToggleCard(context, cx, cy, cw,
                tr("Aqlli Krit (tushayotganda)", "Умный крит (при падении)", "Smart Crit (on fall)"),
                tr("Sakraganda faqat pastga tushganda uradi", "Не бьет на взлете, только при падении", "Waits until falling to land crit"),
                AsxarConfig.triggerSmartCrit, accent);
        cy += 34;

        drawToggleCard(context, cx, cy, cw,
                tr("Legit Miss (Anti-Detect)", "Legit Miss (Анти-детект)", "Legit Miss (Anti-Detect)"),
                tr("2 oddiy / 3 kritdan keyin 1 devorga uradi", "2 обычн. / 3 крита -> 1 промах в стену", "2 hits / 3 crits -> 1 wall miss"),
                AsxarConfig.triggerLegitMiss, accent);
        cy += 34;

        drawToggleCard(context, cx, cy, cw,
                tr("Zarba Rejimi: 1.8 CPS", "Режим удара: 1.8 CPS", "Hit Mode: 1.8 CPS"),
                AsxarConfig.triggerSpamMode
                        ? tr("Hozir: Tez CPS rejimi", "Сейчас: Быстрый CPS", "Active: Spam CPS")
                        : tr("Hozir: 1.9+ Aqlli Tayming", "Сейчас: 1.9+ Умный тайминг", "Active: 1.9+ Cooldown"),
                AsxarConfig.triggerSpamMode, accent);
        cy += 34;

        if (!AsxarConfig.triggerSpamMode) {
            drawSliderRow(context, cx, cy, cw,
                    tr("Zarba taymingi", "Тайминг удара", "Attack Timing"),
                    String.format("%d%%", Math.round(AsxarConfig.triggerTiming * 100)),
                    (AsxarConfig.triggerTiming - 0.80) / 0.20, accent);
        } else {
            drawSliderRow(context, cx, cy, cw,
                    "Min CPS",
                    String.valueOf(AsxarConfig.triggerMinCps),
                    (AsxarConfig.triggerMinCps - 4) / 16.0, accent);
            cy += 26;
            drawSliderRow(context, cx, cy, cw,
                    "Max CPS",
                    String.valueOf(AsxarConfig.triggerMaxCps),
                    (AsxarConfig.triggerMaxCps - 4) / 16.0, accent);
        }
    }

    private void renderMovementTab(DrawContext context, int cx, int cy, int cw, int accent) {
        drawToggleCard(context, cx, cy, cw, "AutoSprint",
                tr("Oldinga yurganda avtomatik yuguradi", "Автоматический спринт вперед", "Auto sprints while moving forward"),
                AsxarConfig.autoSprintEnabled, accent);
    }

    private void renderVisualsTab(DrawContext context, int cx, int cy, int cw, int accent) {
        drawToggleCard(context, cx, cy, cw,
                tr("Dunyo Tumani (WorldFog)", "Туман мира (WorldFog)", "World Fog"),
                tr("Dunyoda rangli tuman hosil qiladi", "Цветной атмосферный туман", "Custom colored world fog"),
                AsxarConfig.worldFogEnabled, accent);
        cy += 36;

        // Fog Color Swatches
        drawRoundedRect(context, cx, cy, cw, 28, 7, 0xFF141822);
        context.drawTextWithShadow(this.textRenderer,
                tr("Tuman rangi:", "Цвет тумана:", "Fog color:"),
                cx + 10, cy + 10, 0xFFD4D4D8);
        int swatchStartX = cx + cw - (FOG_PRESETS.length * 24) - 8;
        for (int i = 0; i < FOG_PRESETS.length; i++) {
            int sx = swatchStartX + i * 24;
            int sy = cy + 6;
            int col = 0xFF000000 | FOG_PRESETS[i];
            drawRoundedRect(context, sx, sy, 18, 16, 4, col);
            if (AsxarConfig.worldFogColor == FOG_PRESETS[i]) {
                drawRoundedOutline(context, sx - 1, sy - 1, 20, 18, 4, 0xFFFFFFFF);
            }
        }
        cy += 34;

        drawSliderRow(context, cx, cy, cw,
                tr("Tuman masofasi", "Дистанция тумана", "Fog Distance"),
                AsxarConfig.worldFogDistance + "m",
                (AsxarConfig.worldFogDistance - 12.0) / (90.0 - 12.0), accent);
        cy += 30;

        drawToggleCard(context, cx, cy, cw, "TargetVisuals (3D Ring)",
                tr("Odamga qaraganda chiroyli halqa", "Красивое 3D кольцо на цели", "Glowing 3D ring on aimed targets"),
                AsxarConfig.targetVisualsEnabled, accent);
        cy += 36;

        drawToggleCard(context, cx, cy, cw, "FullBright",
                tr("Qorong'ida to'liq yorug'lik", "Полная яркость в темноте", "Maximum brightness"),
                AsxarConfig.fullBrightEnabled, accent);
    }

    private void renderClientTab(DrawContext context, int cx, int cy, int cw, int accent) {
        drawToggleCard(context, cx, cy, cw, "HUD ArrayList",
                tr("Ekranda faol modullarni ko'rsatish", "Список активных модулей на экране", "Active module list overlay"),
                AsxarConfig.hudEnabled, accent);
        cy += 36;

        drawToggleCard(context, cx, cy, cw, "TargetHUD",
                tr("Nishon jonini ekranda ko'rsatish", "Карточка здоровья цели", "Target health card"),
                AsxarConfig.targetHudEnabled, accent);
        cy += 36;

        drawRoundedRect(context, cx, cy, cw, 28, 7, 0xFF141822);
        context.drawTextWithShadow(this.textRenderer,
                tr("Menyu rangi:", "Цвет меню:", "Theme accent:"),
                cx + 10, cy + 10, 0xFFD4D4D8);
        int swatchStartX = cx + cw - (ACCENT_PRESETS.length * 24) - 8;
        for (int i = 0; i < ACCENT_PRESETS.length; i++) {
            int sx = swatchStartX + i * 24;
            int sy = cy + 6;
            drawRoundedRect(context, sx, sy, 18, 16, 4, ACCENT_PRESETS[i]);
            if (AsxarConfig.accentColor == ACCENT_PRESETS[i]) {
                drawRoundedOutline(context, sx - 1, sy - 1, 20, 18, 4, 0xFFFFFFFF);
            }
        }
    }

    private void drawToggleCard(DrawContext context, int x, int y, int w, String title, String sub, boolean on, int accent) {
        drawRoundedRect(context, x, y, w, 28, 7, on ? 0xFF18222D : 0xFF141822);
        if (on) {
            drawRoundedOutline(context, x, y, w, 28, 7, accent);
        }
        context.drawTextWithShadow(this.textRenderer, title, x + 10, y + 5, on ? 0xFFFFFFFF : 0xFFD4D4D8);
        context.drawTextWithShadow(this.textRenderer, sub, x + 10, y + 16, 0xFF71717A);

        // Rounded Toggle Switch Pill
        int swX = x + w - 36;
        int swY = y + 8;
        drawRoundedRect(context, swX, swY, 26, 12, 6, on ? accent : 0xFF27272A);
        int knobX = on ? swX + 15 : swX + 2;
        drawRoundedRect(context, knobX, swY + 2, 9, 8, 4, 0xFFFFFFFF);
    }

    private void drawSliderRow(DrawContext context, int x, int y, int w, String label, String valLabel, double ratio, int accent) {
        double clamped = MathHelper.clamp(ratio, 0.0, 1.0);
        drawRoundedRect(context, x, y, w, 22, 6, 0xFF11151E);
        context.drawTextWithShadow(this.textRenderer, label, x + 8, y + 4, 0xFFD4D4D8);
        int vw = this.textRenderer.getWidth(valLabel);
        context.drawTextWithShadow(this.textRenderer, valLabel, x + w - vw - 8, y + 4, accent);

        int barX = x + 8;
        int barY = y + 15;
        int barW = w - 16;
        drawRoundedRect(context, barX, barY, barW, 4, 2, 0xFF27272A);
        int fillW = Math.max(4, (int) (barW * clamped));
        drawRoundedRect(context, barX, barY, fillW, 4, 2, accent);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int wx = winX();
        int wy = winY();
        int ww = winW();

        // Language buttons
        int langStartX = wx + ww - 134;
        int langY = wy + 13;
        for (int i = 0; i < 3; i++) {
            int bx = langStartX + i * 40;
            if (inBox(mouseX, mouseY, bx, langY, 36, 20)) {
                AsxarConfig.language = i;
                return true;
            }
        }

        // Category Tabs
        int tabY = wy + 46;
        int tabGap = 6;
        int tabW = (ww - 16 - tabGap * 3) / 4;
        for (int i = 0; i < 4; i++) {
            int tx = wx + 8 + i * (tabW + tabGap);
            if (inBox(mouseX, mouseY, tx, tabY, tabW, 22)) {
                activeTab = i;
                return true;
            }
        }

        int cx = wx + 12;
        int cy = wy + 76;
        int cw = ww - 24;

        if (activeTab == 0) {
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.triggerBotEnabled = !AsxarConfig.triggerBotEnabled;
                return true;
            }
            cy += 34;
            if (inBox(mouseX, mouseY, cx, cy, cw, 22)) {
                activeSlider = 1;
                updateSlider(mouseX);
                return true;
            }
            cy += 28;
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.triggerSmartCrit = !AsxarConfig.triggerSmartCrit;
                return true;
            }
            cy += 34;
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.triggerLegitMiss = !AsxarConfig.triggerLegitMiss;
                return true;
            }
            cy += 34;
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.triggerSpamMode = !AsxarConfig.triggerSpamMode;
                return true;
            }
            cy += 34;
            if (!AsxarConfig.triggerSpamMode) {
                if (inBox(mouseX, mouseY, cx, cy, cw, 22)) {
                    activeSlider = 2;
                    updateSlider(mouseX);
                    return true;
                }
            } else {
                if (inBox(mouseX, mouseY, cx, cy, cw, 22)) {
                    activeSlider = 3;
                    updateSlider(mouseX);
                    return true;
                }
                cy += 26;
                if (inBox(mouseX, mouseY, cx, cy, cw, 22)) {
                    activeSlider = 4;
                    updateSlider(mouseX);
                    return true;
                }
            }
        } else if (activeTab == 1) {
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.autoSprintEnabled = !AsxarConfig.autoSprintEnabled;
                return true;
            }
        } else if (activeTab == 2) {
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.worldFogEnabled = !AsxarConfig.worldFogEnabled;
                return true;
            }
            cy += 36;
            int swatchStartX = cx + cw - (FOG_PRESETS.length * 24) - 8;
            for (int i = 0; i < FOG_PRESETS.length; i++) {
                if (inBox(mouseX, mouseY, swatchStartX + i * 24, cy + 6, 18, 16)) {
                    AsxarConfig.worldFogColor = FOG_PRESETS[i];
                    return true;
                }
            }
            cy += 34;
            if (inBox(mouseX, mouseY, cx, cy, cw, 22)) {
                activeSlider = 5;
                updateSlider(mouseX);
                return true;
            }
            cy += 30;
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.targetVisualsEnabled = !AsxarConfig.targetVisualsEnabled;
                return true;
            }
            cy += 36;
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.fullBrightEnabled = !AsxarConfig.fullBrightEnabled;
                return true;
            }
        } else {
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.hudEnabled = !AsxarConfig.hudEnabled;
                return true;
            }
            cy += 36;
            if (inBox(mouseX, mouseY, cx, cy, cw, 28)) {
                AsxarConfig.targetHudEnabled = !AsxarConfig.targetHudEnabled;
                return true;
            }
            cy += 36;
            int swatchStartX = cx + cw - (ACCENT_PRESETS.length * 24) - 8;
            for (int i = 0; i < ACCENT_PRESETS.length; i++) {
                if (inBox(mouseX, mouseY, swatchStartX + i * 24, cy + 6, 18, 16)) {
                    AsxarConfig.accentColor = ACCENT_PRESETS[i];
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (activeSlider != 0 && button == 0) {
            updateSlider(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        activeSlider = 0;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void updateSlider(double mouseX) {
        int barX = winX() + 20;
        int barW = winW() - 40;
        double ratio = MathHelper.clamp((mouseX - barX) / (double) barW, 0.0, 1.0);
        if (activeSlider == 1) {
            AsxarConfig.triggerRange = Math.round((2.8 + ratio * 3.2) * 10.0) / 10.0;
        } else if (activeSlider == 2) {
            AsxarConfig.triggerTiming = Math.round((0.80 + ratio * 0.20) * 100.0) / 100.0;
        } else if (activeSlider == 3) {
            AsxarConfig.triggerMinCps = Math.min(AsxarConfig.triggerMaxCps, 4 + (int) Math.round(ratio * 16));
        } else if (activeSlider == 4) {
            AsxarConfig.triggerMaxCps = Math.max(AsxarConfig.triggerMinCps, 4 + (int) Math.round(ratio * 16));
        } else if (activeSlider == 5) {
            AsxarConfig.worldFogDistance = 12 + (int) Math.round(ratio * 78);
        }
    }

    private boolean inBox(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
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

    public static void drawRoundedRect(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        int rad = Math.min(r, Math.min(w, h) / 2);
        if (rad <= 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        // Center body
        ctx.fill(x, y + rad, x + w, y + h - rad, color);
        // Top and bottom rounded strips
        for (int dy = 0; dy < rad; dy++) {
            int dx = rad - (int) Math.round(Math.sqrt(rad * rad - (rad - dy - 0.5) * (rad - dy - 0.5)));
            ctx.fill(x + dx, y + dy, x + w - dx, y + dy + 1, color);
            ctx.fill(x + dx, y + h - dy - 1, x + w - dx, y + h - dy, color);
        }
    }

    public static void drawRoundedOutline(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        if (w <= 2 || h <= 2) return;
        int rad = Math.min(r, Math.min(w, h) / 2);
        ctx.fill(x + rad, y, x + w - rad, y + 1, color);
        ctx.fill(x + rad, y + h - 1, x + w - rad, y + h, color);
        ctx.fill(x, y + rad, x + 1, y + h - rad, color);
        ctx.fill(x + w - 1, y + rad, x + w, y + h - rad, color);
        for (int dy = 0; dy < rad; dy++) {
            int dx = rad - (int) Math.round(Math.sqrt(rad * rad - (rad - dy - 0.5) * (rad - dy - 0.5)));
            ctx.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, color);
            ctx.fill(x + w - dx - 1, y + dy, x + w - dx, y + dy + 1, color);
            ctx.fill(x + dx, y + h - dy - 1, x + dx + 1, y + h - dy, color);
            ctx.fill(x + w - dx - 1, y + h - dy - 1, x + w - dx, y + h - dy, color);
        }
    }
}
