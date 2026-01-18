package net.autotrost.region;

import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс представляющий регион для фарма Nether Wart
 * Поддерживает два режима: прямоугольная область (два угла) и радиус вокруг игрока
 */
public class FarmRegion {
    private String name;
    private BlockPos pos1;
    private BlockPos pos2;
    private int radius;
    private boolean useRadius;

    public FarmRegion(String name) {
        this.name = name;
        this.pos1 = null;
        this.pos2 = null;
        this.radius = 10;
        this.useRadius = false;
    }

    public FarmRegion(String name, BlockPos pos1, BlockPos pos2) {
        this.name = name;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.radius = 10;
        this.useRadius = false;
    }

    public FarmRegion(String name, int radius) {
        this.name = name;
        this.pos1 = null;
        this.pos2 = null;
        this.radius = radius;
        this.useRadius = true;
    }

    /**
     * Проверяет, находится ли блок в регионе
     */
    public boolean contains(BlockPos pos, BlockPos playerPos) {
        if (useRadius) {
            // Режим радиуса: проверка дистанции от игрока
            return playerPos.getSquaredDistance(pos) <= radius * radius;
        } else {
            // Режим двух углов: проверка границ
            if (pos1 == null || pos2 == null) return false;

            int minX = Math.min(pos1.getX(), pos2.getX());
            int maxX = Math.max(pos1.getX(), pos2.getX());
            int minY = Math.min(pos1.getY(), pos2.getY());
            int maxY = Math.max(pos1.getY(), pos2.getY());
            int minZ = Math.min(pos1.getZ(), pos2.getZ());
            int maxZ = Math.max(pos1.getZ(), pos2.getZ());

            return pos.getX() >= minX && pos.getX() <= maxX &&
                   pos.getY() >= minY && pos.getY() <= maxY &&
                   pos.getZ() >= minZ && pos.getZ() <= maxZ;
        }
    }

    /**
     * Возвращает все блоки в регионе
     */
    public List<BlockPos> getAllBlocks(BlockPos playerPos) {
        List<BlockPos> blocks = new ArrayList<>();

        if (useRadius) {
            // Режим радиуса: итерация по кубу вокруг игрока
            for (int x = -radius; x <= radius; x++) {
                for (int y = -radius; y <= radius; y++) {
                    for (int z = -radius; z <= radius; z++) {
                        BlockPos pos = playerPos.add(x, y, z);
                        if (playerPos.getSquaredDistance(pos) <= radius * radius) {
                            blocks.add(pos);
                        }
                    }
                }
            }
        } else {
            // Режим двух углов: итерация по прямоугольнику
            if (pos1 == null || pos2 == null) return blocks;

            int minX = Math.min(pos1.getX(), pos2.getX());
            int maxX = Math.max(pos1.getX(), pos2.getX());
            int minY = Math.min(pos1.getY(), pos2.getY());
            int maxY = Math.max(pos1.getY(), pos2.getY());
            int minZ = Math.min(pos1.getZ(), pos2.getZ());
            int maxZ = Math.max(pos1.getZ(), pos2.getZ());

            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        blocks.add(new BlockPos(x, y, z));
                    }
                }
            }
        }

        return blocks;
    }

    /**
     * Проверяет валидность региона
     */
    public boolean isValid() {
        if (useRadius) {
            return radius > 0;
        } else {
            return pos1 != null && pos2 != null;
        }
    }

    /**
     * Получает объем региона (количество блоков)
     */
    public int getVolume() {
        if (!isValid()) return 0;

        if (useRadius) {
            // Приблизительный объем сферы
            return (int) ((4.0 / 3.0) * Math.PI * radius * radius * radius);
        } else {
            int dx = Math.abs(pos2.getX() - pos1.getX()) + 1;
            int dy = Math.abs(pos2.getY() - pos1.getY()) + 1;
            int dz = Math.abs(pos2.getZ() - pos1.getZ()) + 1;
            return dx * dy * dz;
        }
    }

    /**
     * Получает минимальную позицию (для рендера)
     */
    public BlockPos getMinPos() {
        if (pos1 == null || pos2 == null) return null;
        return new BlockPos(
            Math.min(pos1.getX(), pos2.getX()),
            Math.min(pos1.getY(), pos2.getY()),
            Math.min(pos1.getZ(), pos2.getZ())
        );
    }

    /**
     * Получает максимальную позицию (для рендера)
     */
    public BlockPos getMaxPos() {
        if (pos1 == null || pos2 == null) return null;
        return new BlockPos(
            Math.max(pos1.getX(), pos2.getX()),
            Math.max(pos1.getY(), pos2.getY()),
            Math.max(pos1.getZ(), pos2.getZ())
        );
    }

    // Геттеры и сеттеры
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BlockPos getPos1() { return pos1; }
    public void setPos1(BlockPos pos1) { this.pos1 = pos1; }

    public BlockPos getPos2() { return pos2; }
    public void setPos2(BlockPos pos2) { this.pos2 = pos2; }

    public int getRadius() { return radius; }
    public void setRadius(int radius) { this.radius = radius; }

    public boolean isUseRadius() { return useRadius; }
    public void setUseRadius(boolean useRadius) { this.useRadius = useRadius; }

    @Override
    public String toString() {
        if (useRadius) {
            return name + " (Radius: " + radius + ")";
        } else {
            return name + " (Pos1: " + pos1 + ", Pos2: " + pos2 + ")";
        }
    }
}
