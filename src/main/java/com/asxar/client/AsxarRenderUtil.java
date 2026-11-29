package com.asxar.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class AsxarRenderUtil {
    // Haqiqiy OpenGL vektor dumaloq to'rtburchak (piksel zinapoyasisiz!)
    public static void drawSmoothRoundedRect(DrawContext context, float x, float y, float w, float h, float r, int argb) {
        if (w <= 0 || h <= 0) return;
        float rad = Math.min(r, Math.min(w, h) * 0.5f);
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float red = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        buf.vertex(mat, x + w * 0.5f, y + h * 0.5f, 0).color(red, g, b, a).next();

        int segs = 10;
        // 4 corners: top-left, bottom-left, bottom-right, top-right
        addCornerArc(buf, mat, x + rad, y + rad, rad, 180, 270, segs, red, g, b, a);
        addCornerArc(buf, mat, x + rad, y + h - rad, rad, 90, 180, segs, red, g, b, a);
        addCornerArc(buf, mat, x + w - rad, y + h - rad, rad, 0, 90, segs, red, g, b, a);
        addCornerArc(buf, mat, x + w - rad, y + rad, rad, 270, 360, segs, red, g, b, a);
        // Close fan
        buf.vertex(mat, x, y + rad, 0).color(red, g, b, a).next();

        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.disableBlend();
    }

    public static void drawSmoothRoundedOutline(DrawContext context, float x, float y, float w, float h, float r, int argb) {
        if (w <= 1 || h <= 1) return;
        float rad = Math.min(r, Math.min(w, h) * 0.5f);
        float a = ((argb >>> 24) & 0xFF) / 255.0f;
        float red = ((argb >>> 16) & 0xFF) / 255.0f;
        float g = ((argb >>> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;

        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        int segs = 10;
        float[][] pts = new float[(segs + 1) * 4][2];
        int idx = 0;
        idx = fillCornerArc(pts, idx, x + rad, y + rad, rad, 180, 270, segs);
        idx = fillCornerArc(pts, idx, x + rad, y + h - rad, rad, 90, 180, segs);
        idx = fillCornerArc(pts, idx, x + w - rad, y + h - rad, rad, 0, 90, segs);
        idx = fillCornerArc(pts, idx, x + w - rad, y + rad, rad, 270, 360, segs);

        for (int i = 0; i < idx; i++) {
            int next = (i + 1) % idx;
            buf.vertex(mat, pts[i][0], pts[i][1], 0).color(red, g, b, a).next();
            buf.vertex(mat, pts[next][0], pts[next][1], 0).color(red, g, b, a).next();
        }

        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.disableBlend();
    }

    private static int fillCornerArc(float[][] out, int idx, float cx, float cy, float r, float startDeg, float endDeg, int segs) {
        for (int i = 0; i <= segs; i++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * (i / (double) segs));
            out[idx][0] = cx + (float) (Math.cos(rad) * r);
            out[idx][1] = cy - (float) (Math.sin(rad) * r);
            idx++;
        }
        return idx;
    }

    private static void addCornerArc(BufferBuilder buf, Matrix4f mat, float cx, float cy, float r, float startDeg, float endDeg, int segs, float red, float g, float b, float a) {
        for (int i = 0; i <= segs; i++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * (i / (double) segs));
            float px = cx + (float) (Math.cos(rad) * r);
            float py = cy - (float) (Math.sin(rad) * r);
            buf.vertex(mat, px, py, 0).color(red, g, b, a).next();
        }
    }

    public static void drawAnimatedTitleBackground(DrawContext context, int w, int h, int accent) {
        context.fill(0, 0, w, h, 0xFF07090E);
        double t = System.currentTimeMillis() * 0.0012;
        float ar = ((accent >> 16) & 0xFF) / 255.0f;
        float ag = ((accent >> 8) & 0xFF) / 255.0f;
        float ab = (accent & 0xFF) / 255.0f;

        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        for (int band = 0; band < 3; band++) {
            BufferBuilder buf = Tessellator.getInstance().getBuffer();
            buf.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            int steps = 28;
            for (int i = 0; i <= steps; i++) {
                float x = (w * i) / (float) steps;
                float yTop = h * (0.45f + band * 0.12f)
                        + (float) Math.sin(x * 0.006 + t * (0.9 + band * 0.3) + band) * 38.0f;
                float r = band == 2 ? 0.48f : ar;
                float g = band == 2 ? 0.22f : ag;
                float b = band == 2 ? 0.92f : ab;
                buf.vertex(mat, x, yTop, 0).color(r, g, b, 0.14f).next();
                buf.vertex(mat, x, h, 0).color(0.03f, 0.04f, 0.06f, 0.02f).next();
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }
        RenderSystem.disableBlend();
    }

    public static void draw3DBox(MatrixStack matrices, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, float r, float g, float b, float a) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().getBuffer();
        buf.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        // Bottom
        line(buf, mat, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(buf, mat, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(buf, mat, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(buf, mat, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
        // Top
        line(buf, mat, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buf, mat, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(buf, mat, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buf, mat, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        // Verticals
        line(buf, mat, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(buf, mat, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buf, mat, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(buf, mat, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void line(BufferBuilder buf, Matrix4f mat, double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a) {
        buf.vertex(mat, (float) x1, (float) y1, (float) z1).color(r, g, b, a).next();
        buf.vertex(mat, (float) x2, (float) y2, (float) z2).color(r, g, b, a).next();
    }
}
