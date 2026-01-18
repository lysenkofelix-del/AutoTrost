package net.autotrost.module.farm;

import net.autotrost.gui.themes.Theme;
import net.autotrost.region.FarmRegion;
import net.autotrost.util.RenderUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;

import java.awt.Color;
import java.util.List;

/**
 * ESP рендер для визуализации регионов и блоков
 * Показывает:
 * - Выделенный регион
 * - Готовые к сбору блоки (зеленый)
 * - Текущий целевой блок (желтый)
 */
public class NetherWartRenderer {
    private final AutoNetherWartModule module;
    private Theme theme = Theme.NETHER_DARK;

    public NetherWartRenderer(AutoNetherWartModule module) {
        this.module = module;
    }

    /**
     * Рендерит ESP в мире
     */
    public void render(MatrixStack matrices, float tickDelta) {
        if (!module.isEnabled()) {
            return;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) {
            return;
        }

        // Рендерим регион
        renderRegion(matrices);

        // Рендерим готовые к сбору блоки
        renderGrownWarts(matrices);

        // Рендерим текущую цель
        renderCurrentTarget(matrices);
    }

    /**
     * Рендерит границы региона
     */
    private void renderRegion(MatrixStack matrices) {
        FarmRegion region = module.getRegionManager().getActiveRegion();
        if (region == null || !region.isValid()) {
            return;
        }

        if (region.isUseRadius()) {
            // Для радиуса рендерим сферу вокруг игрока
            renderRadiusRegion(matrices, region);
        } else {
            // Для двух точек рендерим прямоугольник
            renderBoxRegion(matrices, region);
        }
    }

    /**
     * Рендерит регион в режиме радиуса
     */
    private void renderRadiusRegion(MatrixStack matrices, FarmRegion region) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        BlockPos playerPos = mc.player.getBlockPos();
        int radius = region.getRadius();

        // Рендерим границы куба (упрощенная версия сферы)
        BlockPos min = playerPos.add(-radius, -radius, -radius);
        BlockPos max = playerPos.add(radius, radius, radius);

        Color fillColor = Theme.withAlpha(theme.getAccent(), 30);
        Color outlineColor = Theme.withAlpha(theme.getHighlight(), 150);

        RenderUtils.drawRegion(matrices, min, max, fillColor, outlineColor);
    }

    /**
     * Рендерит регион в режиме двух точек
     */
    private void renderBoxRegion(MatrixStack matrices, FarmRegion region) {
        BlockPos pos1 = region.getPos1();
        BlockPos pos2 = region.getPos2();

        if (pos1 == null || pos2 == null) {
            return;
        }

        Color fillColor = Theme.withAlpha(theme.getAccent(), 30);
        Color outlineColor = Theme.withAlpha(theme.getHighlight(), 150);

        RenderUtils.drawRegion(matrices, pos1, pos2, fillColor, outlineColor);

        // Рендерим маркеры на углах
        renderCornerMarker(matrices, pos1, Color.GREEN);
        renderCornerMarker(matrices, pos2, Color.BLUE);
    }

    /**
     * Рендерит маркер угла региона
     */
    private void renderCornerMarker(MatrixStack matrices, BlockPos pos, Color color) {
        Color markerColor = Theme.withAlpha(color, 200);
        RenderUtils.drawBlock(matrices, pos, markerColor, true);
    }

    /**
     * Рендерит готовые к сбору блоки
     */
    private void renderGrownWarts(MatrixStack matrices) {
        List<BlockPos> grownWarts = module.getGrownWarts();

        Color grownColor = new Color(100, 255, 100); // Зеленый

        for (BlockPos pos : grownWarts) {
            // Пропускаем текущую цель (она рендерится отдельно)
            if (pos.equals(module.getCurrentTarget())) {
                continue;
            }

            RenderUtils.drawBlock(matrices, pos, grownColor, false);
        }
    }

    /**
     * Рендерит текущий целевой блок
     */
    private void renderCurrentTarget(MatrixStack matrices) {
        BlockPos target = module.getCurrentTarget();
        if (target == null) {
            return;
        }

        // Желтый цвет с пульсацией
        long time = System.currentTimeMillis();
        float pulse = (float) Math.sin(time / 200.0) * 0.3f + 0.7f;

        Color targetColor = new Color(
            255,
            (int) (255 * pulse),
            0,
            200
        );

        RenderUtils.drawBlock(matrices, target, targetColor, true);
    }

    /**
     * Устанавливает тему для рендера
     */
    public void setTheme(Theme theme) {
        this.theme = theme;
    }

    /**
     * Рендерит информацию на экране (HUD)
     */
    public void renderHUD(MatrixStack matrices, int screenWidth, int screenHeight) {
        if (!module.isEnabled()) {
            return;
        }

        int x = 10;
        int y = 10;
        int lineHeight = 12;

        MinecraftClient mc = MinecraftClient.getInstance();

        // Фон
        RenderUtils.drawRoundedRect(
            matrices,
            x - 5, y - 5,
            200, lineHeight * 5 + 5,
            4,
            Theme.withAlpha(theme.getBackground(), 180)
        );

        // Заголовок
        mc.textRenderer.draw(
            matrices,
            "§l§6Auto Nether Wart",
            x, y,
            -1
        );

        y += lineHeight;

        // Статус
        String status = module.getStatus();
        Color statusColor = getStatusColor(status);
        mc.textRenderer.draw(
            matrices,
            "Status: " + status,
            x, y,
            statusColor.getRGB()
        );

        y += lineHeight;

        // Статистика
        mc.textRenderer.draw(
            matrices,
            "Broken: " + module.getBlocksBroken(),
            x, y,
            theme.getText().getRGB()
        );

        y += lineHeight;

        mc.textRenderer.draw(
            matrices,
            "Planted: " + module.getBlocksPlanted(),
            x, y,
            theme.getText().getRGB()
        );

        y += lineHeight;

        // Регион
        FarmRegion region = module.getRegionManager().getActiveRegion();
        String regionInfo = region != null ? region.getName() : "No region";
        mc.textRenderer.draw(
            matrices,
            "Region: " + regionInfo,
            x, y,
            theme.getText().getRGB()
        );
    }

    /**
     * Получает цвет статуса
     */
    private Color getStatusColor(String status) {
        switch (status) {
            case "Farming":
                return Color.GREEN;
            case "Idle":
                return Color.YELLOW;
            default:
                return Color.GRAY;
        }
    }
}
