package net.autotrost.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Утилита для рендера ESP (визуализация регионов и блоков)
 */
public class RenderUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    /**
     * Подготовка к 3D рендеру
     */
    public static void setupRender() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
    }

    /**
     * Завершение 3D рендера
     */
    public static void endRender() {
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Рендерит полупрозрачный бокс (заполненный)
     */
    public static void drawFilledBox(MatrixStack matrices, Box box, Color color) {
        setupRender();

        Vec3d camPos = mc.gameRenderer.getCamera().getPos();
        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        buffer.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = color.getAlpha() / 255f;

        // Bottom face
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a).next();

        // Top face
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a).next();

        tessellator.draw();

        matrices.pop();
        endRender();
    }

    /**
     * Рендерит контур бокса (линии)
     */
    public static void drawOutlineBox(MatrixStack matrices, Box box, Color color, float lineWidth) {
        setupRender();
        RenderSystem.lineWidth(lineWidth);

        Vec3d camPos = mc.gameRenderer.getCamera().getPos();
        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        buffer.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = color.getAlpha() / 255f;

        // Bottom face
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a).next();

        // Top face
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a).next();

        // Vertical lines
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a).next();
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a).next();

        tessellator.draw();

        matrices.pop();
        RenderSystem.lineWidth(1.0f);
        endRender();
    }

    /**
     * Рендерит блок (комбинация заполненного и контура)
     */
    public static void drawBlock(MatrixStack matrices, BlockPos pos, Color color, boolean outline) {
        Box box = new Box(pos);
        drawFilledBox(matrices, box, new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));

        if (outline) {
            drawOutlineBox(matrices, box, color, 2.0f);
        }
    }

    /**
     * Рендерит регион между двумя точками
     */
    public static void drawRegion(MatrixStack matrices, BlockPos pos1, BlockPos pos2, Color fillColor, Color outlineColor) {
        int minX = Math.min(pos1.getX(), pos2.getX());
        int minY = Math.min(pos1.getY(), pos2.getY());
        int minZ = Math.min(pos1.getZ(), pos2.getZ());
        int maxX = Math.max(pos1.getX(), pos2.getX()) + 1;
        int maxY = Math.max(pos1.getY(), pos2.getY()) + 1;
        int maxZ = Math.max(pos1.getZ(), pos2.getZ()) + 1;

        Box box = new Box(minX, minY, minZ, maxX, maxY, maxZ);

        drawFilledBox(matrices, box, fillColor);
        drawOutlineBox(matrices, box, outlineColor, 2.0f);
    }

    /**
     * Рендерит 2D прямоугольник с скругленными углами
     */
    public static void drawRoundedRect(MatrixStack matrices, int x, int y, int width, int height, int radius, Color color) {
        // Основной прямоугольник
        drawRect(matrices, x + radius, y, width - radius * 2, height, color);
        drawRect(matrices, x, y + radius, radius, height - radius * 2, color);
        drawRect(matrices, x + width - radius, y + radius, radius, height - radius * 2, color);

        // Углы (упрощенная версия)
        drawRect(matrices, x, y, radius, radius, color);
        drawRect(matrices, x + width - radius, y, radius, radius, color);
        drawRect(matrices, x, y + height - radius, radius, radius, color);
        drawRect(matrices, x + width - radius, y + height - radius, radius, radius, color);
    }

    /**
     * Рендерит обычный прямоугольник
     */
    public static void drawRect(MatrixStack matrices, int x, int y, int width, int height, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float a = color.getAlpha() / 255f;

        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        buffer.vertex(matrix, x, y + height, 0).color(r, g, b, a).next();
        buffer.vertex(matrix, x + width, y + height, 0).color(r, g, b, a).next();
        buffer.vertex(matrix, x + width, y, 0).color(r, g, b, a).next();
        buffer.vertex(matrix, x, y, 0).color(r, g, b, a).next();

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }

    /**
     * Рендерит градиент
     */
    public static void drawGradient(MatrixStack matrices, int x, int y, int width, int height, Color colorStart, Color colorEnd) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float r1 = colorStart.getRed() / 255f;
        float g1 = colorStart.getGreen() / 255f;
        float b1 = colorStart.getBlue() / 255f;
        float a1 = colorStart.getAlpha() / 255f;

        float r2 = colorEnd.getRed() / 255f;
        float g2 = colorEnd.getGreen() / 255f;
        float b2 = colorEnd.getBlue() / 255f;
        float a2 = colorEnd.getAlpha() / 255f;

        buffer.vertex(matrix, x, y + height, 0).color(r2, g2, b2, a2).next();
        buffer.vertex(matrix, x + width, y + height, 0).color(r2, g2, b2, a2).next();
        buffer.vertex(matrix, x + width, y, 0).color(r1, g1, b1, a1).next();
        buffer.vertex(matrix, x, y, 0).color(r1, g1, b1, a1).next();

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.disableBlend();
    }
}
