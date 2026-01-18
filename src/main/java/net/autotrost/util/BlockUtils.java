package net.autotrost.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Утилита для работы с блоками
 */
public class BlockUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    /**
     * Проверяет, является ли блок полностью выросшим наростом
     */
    public static boolean isGrownNetherWart(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);

        if (!state.isOf(Blocks.NETHER_WART)) {
            return false;
        }

        // Проверяем стадию роста (3 - полностью выросший)
        int age = state.get(NetherWartBlock.AGE);
        return age == 3;
    }

    /**
     * Проверяет, является ли блок наростом (любой стадии)
     */
    public static boolean isNetherWart(World world, BlockPos pos) {
        return world.getBlockState(pos).isOf(Blocks.NETHER_WART);
    }

    /**
     * Проверяет, является ли блок Soul Sand
     */
    public static boolean isSoulSand(World world, BlockPos pos) {
        return world.getBlockState(pos).isOf(Blocks.SOUL_SAND);
    }

    /**
     * ВАЖНО: Проверяет, что блок нароста находится НАД soul sand
     * Это критично для правильной работы фарма
     */
    public static boolean isValidNetherWartPosition(World world, BlockPos pos) {
        // Проверяем что блок - нарост
        if (!isNetherWart(world, pos)) {
            return false;
        }

        // Проверяем что под ним soul sand
        BlockPos below = pos.down();
        return isSoulSand(world, below);
    }

    /**
     * Проверяет, готов ли блок к сбору (полностью вырос И над soul sand)
     */
    public static boolean isReadyToHarvest(World world, BlockPos pos) {
        return isValidNetherWartPosition(world, pos) && isGrownNetherWart(world, pos);
    }

    /**
     * Проверяет, можно ли посадить нарост на этот блок
     */
    public static boolean canPlantNetherWart(World world, BlockPos pos) {
        // Блок должен быть воздухом
        if (!world.getBlockState(pos).isAir()) {
            return false;
        }

        // Под ним должен быть soul sand
        return isSoulSand(world, pos.down());
    }

    /**
     * Получает стадию роста нароста (0-3)
     */
    public static int getNetherWartAge(World world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (!state.isOf(Blocks.NETHER_WART)) {
            return -1;
        }
        return state.get(NetherWartBlock.AGE);
    }

    /**
     * Находит слот с наростом в инвентаре игрока
     * @return индекс слота или -1 если нарост не найден
     */
    public static int findNetherWartSlot() {
        if (mc.player == null) return -1;

        // Ищем в хотбаре (слоты 0-8)
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.NETHER_WART) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Проверяет, есть ли у игрока нарост в инвентаре
     */
    public static boolean hasNetherWart() {
        return findNetherWartSlot() != -1;
    }

    /**
     * Подсчитывает количество нароста в инвентаре
     */
    public static int countNetherWart() {
        if (mc.player == null) return 0;

        int count = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.NETHER_WART) {
                count += stack.getCount();
            }
        }

        return count;
    }

    /**
     * Получает дистанцию от игрока до блока
     */
    public static double getDistanceToBlock(BlockPos pos) {
        if (mc.player == null) return Double.MAX_VALUE;
        return mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    /**
     * Проверяет, находится ли блок в пределах досягаемости
     */
    public static boolean isBlockInRange(BlockPos pos, double maxRange) {
        return Math.sqrt(getDistanceToBlock(pos)) <= maxRange;
    }
}
