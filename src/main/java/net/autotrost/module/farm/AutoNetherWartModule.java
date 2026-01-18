package net.autotrost.module.farm;

import net.autotrost.region.FarmRegion;
import net.autotrost.region.RegionManager;
import net.autotrost.util.BlockUtils;
import net.autotrost.util.PacketUtils;
import net.autotrost.util.RotationUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.*;

/**
 * Модуль автоматического фарма Nether Wart
 * Категория: Farm
 *
 * ВАЖНО:
 * - Ломаем ТОЛЬКО блоки нароста на Y+1 от soul sand
 * - Используем только пакеты для обхода античитов
 * - Проверяем стадию роста (должна быть 3 - полностью выросший)
 */
public class AutoNetherWartModule {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    // Статус модуля
    private boolean enabled = false;
    private boolean farming = false;

    // Настройки
    private int breakDelay = 150;           // Задержка между ломанием блоков (мс)
    private int placeDelay = 100;           // Задержка между посадкой блоков (мс)
    private int blocksPerTick = 3;          // Количество блоков за тик
    private double maxRange = 4.5;          // Максимальная дистанция до блока

    // Опции
    private boolean autoReplant = true;     // Автоматическая пересадка
    private boolean onlyGrown = true;       // Ломать только полностью выросший
    private boolean rotateHead = true;      // Поворачивать голову к блоку
    private boolean swingArm = true;        // Махать рукой
    private boolean silentMode = false;     // Тихий режим (без свинга)
    private boolean antiCheat = true;       // Обход античитов

    // Система регионов
    private final RegionManager regionManager;

    // Статистика
    private int blocksBroken = 0;
    private int blocksPlanted = 0;
    private int itemsCollected = 0;

    // Текущая цель и очередь
    private BlockPos currentTarget = null;
    private final Queue<BlockPos> breakQueue = new LinkedList<>();
    private final Queue<BlockPos> plantQueue = new LinkedList<>();

    // Таймеры
    private long lastBreakTime = 0;
    private long lastPlantTime = 0;

    // Список готовых к сбору блоков (для рендера)
    private final List<BlockPos> grownWarts = new ArrayList<>();

    // Рандом для античита
    private final Random random = new Random();

    public AutoNetherWartModule() {
        this.regionManager = new RegionManager();
    }

    /**
     * Включает/выключает модуль
     */
    public void toggle() {
        enabled = !enabled;
        if (!enabled) {
            stop();
        }
    }

    /**
     * Устанавливает состояние модуля
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) {
            stop();
        }
    }

    /**
     * Останавливает фарм
     */
    public void stop() {
        farming = false;
        currentTarget = null;
        breakQueue.clear();
        plantQueue.clear();
        grownWarts.clear();
    }

    /**
     * Сбрасывает статистику
     */
    public void resetStats() {
        blocksBroken = 0;
        blocksPlanted = 0;
        itemsCollected = 0;
    }

    /**
     * Главный метод обновления (вызывать каждый тик)
     */
    public void onUpdate() {
        if (!enabled || mc.player == null || mc.world == null) {
            return;
        }

        // Проверяем наличие активного региона
        if (!regionManager.hasActiveRegion()) {
            return;
        }

        farming = true;

        // Обновляем список готовых к сбору блоков
        updateGrownWarts();

        // Обрабатываем очереди
        processQueues();
    }

    /**
     * Обновляет список полностью выросших наростов
     */
    private void updateGrownWarts() {
        grownWarts.clear();

        FarmRegion region = regionManager.getActiveRegion();
        if (region == null || mc.player == null || mc.world == null) {
            return;
        }

        BlockPos playerPos = mc.player.getBlockPos();
        List<BlockPos> blocks = region.getAllBlocks(playerPos);

        for (BlockPos pos : blocks) {
            // Проверяем дистанцию
            if (!BlockUtils.isBlockInRange(pos, maxRange)) {
                continue;
            }

            // Проверяем что это валидный нарост
            if (!BlockUtils.isValidNetherWartPosition(mc.world, pos)) {
                continue;
            }

            // Если включено "только выросшие", проверяем стадию роста
            if (onlyGrown && !BlockUtils.isGrownNetherWart(mc.world, pos)) {
                continue;
            }

            grownWarts.add(pos);

            // Добавляем в очередь на ломание
            if (!breakQueue.contains(pos) && !pos.equals(currentTarget)) {
                breakQueue.offer(pos);
            }
        }

        // Сортируем очередь по дистанции (ближайшие первыми)
        if (antiCheat && random.nextBoolean()) {
            // Иногда рандомизируем порядок для обхода античитов
            List<BlockPos> list = new ArrayList<>(breakQueue);
            Collections.shuffle(list);
            breakQueue.clear();
            breakQueue.addAll(list);
        }
    }

    /**
     * Обрабатывает очереди ломания и посадки
     */
    private void processQueues() {
        long currentTime = System.currentTimeMillis();
        int actionsThisTick = 0;

        // Обработка очереди ломания
        while (!breakQueue.isEmpty() && actionsThisTick < blocksPerTick) {
            if (currentTime - lastBreakTime < getRandomizedDelay(breakDelay)) {
                break;
            }

            BlockPos pos = breakQueue.poll();
            if (pos == null) break;

            if (breakBlock(pos)) {
                lastBreakTime = currentTime;
                actionsThisTick++;

                // Добавляем в очередь на посадку если включено
                if (autoReplant) {
                    plantQueue.offer(pos);
                }
            }
        }

        // Обработка очереди посадки
        while (!plantQueue.isEmpty() && actionsThisTick < blocksPerTick) {
            if (currentTime - lastPlantTime < getRandomizedDelay(placeDelay)) {
                break;
            }

            BlockPos pos = plantQueue.poll();
            if (pos == null) break;

            if (placeBlock(pos)) {
                lastPlantTime = currentTime;
                actionsThisTick++;
            }
        }
    }

    /**
     * Ломает блок через пакеты
     */
    private boolean breakBlock(BlockPos pos) {
        if (mc.world == null || mc.player == null) {
            return false;
        }

        // Проверяем что блок все еще валиден
        if (!BlockUtils.isValidNetherWartPosition(mc.world, pos)) {
            return false;
        }

        // Проверяем дистанцию
        if (!BlockUtils.isBlockInRange(pos, maxRange)) {
            return false;
        }

        currentTarget = pos;

        // Поворот головы к блоку (если включено)
        if (rotateHead) {
            RotationUtils.Rotation rotation = RotationUtils.getRotationToBlock(pos);

            // Добавляем случайное отклонение для обхода античитов
            if (antiCheat) {
                rotation = RotationUtils.addRandomness(rotation, 2.0f);
            }

            PacketUtils.sendRotation(rotation.yaw, rotation.pitch);
        }

        // Ломаем блок (нарост ломается мгновенно)
        PacketUtils.instantBreakBlock(pos, Direction.UP);

        // Свинг руки (если включено и не silent mode)
        if (swingArm && !silentMode) {
            PacketUtils.swingHand(Hand.MAIN_HAND);
        }

        blocksBroken++;
        currentTarget = null;

        return true;
    }

    /**
     * Сажает блок через пакеты
     */
    private boolean placeBlock(BlockPos pos) {
        if (mc.world == null || mc.player == null) {
            return false;
        }

        // Проверяем что можно посадить
        if (!BlockUtils.canPlantNetherWart(mc.world, pos)) {
            return false;
        }

        // Проверяем наличие нароста в инвентаре
        int slot = BlockUtils.findNetherWartSlot();
        if (slot == -1) {
            return false;
        }

        // Переключаем слот (если нужно)
        int currentSlot = mc.player.getInventory().selectedSlot;
        if (slot != currentSlot) {
            PacketUtils.switchSlot(slot);
        }

        // Поворот головы
        if (rotateHead) {
            RotationUtils.Rotation rotation = RotationUtils.getRotationToBlock(pos.down());

            if (antiCheat) {
                rotation = RotationUtils.addRandomness(rotation, 2.0f);
            }

            PacketUtils.sendRotation(rotation.yaw, rotation.pitch);
        }

        // Размещаем блок на soul sand (pos.down())
        PacketUtils.placeBlockOnTop(pos.down(), Hand.MAIN_HAND);

        // Свинг руки
        if (swingArm && !silentMode) {
            PacketUtils.swingHand(Hand.MAIN_HAND);
        }

        // Возвращаем предыдущий слот
        if (slot != currentSlot) {
            PacketUtils.switchSlot(currentSlot);
        }

        blocksPlanted++;

        return true;
    }

    /**
     * Получает рандомизированную задержку для обхода античитов
     */
    private int getRandomizedDelay(int baseDelay) {
        if (!antiCheat) {
            return baseDelay;
        }

        // Добавляем случайное отклонение ±25 мс
        return baseDelay + random.nextInt(50) - 25;
    }

    /**
     * Обновляет статистику предметов
     */
    public void updateItemCount() {
        itemsCollected = BlockUtils.countNetherWart();
    }

    // ==================== ГЕТТЕРЫ И СЕТТЕРЫ ====================

    public boolean isEnabled() { return enabled; }
    public boolean isFarming() { return farming; }

    public int getBreakDelay() { return breakDelay; }
    public void setBreakDelay(int delay) { this.breakDelay = delay; }

    public int getPlaceDelay() { return placeDelay; }
    public void setPlaceDelay(int delay) { this.placeDelay = delay; }

    public int getBlocksPerTick() { return blocksPerTick; }
    public void setBlocksPerTick(int blocks) { this.blocksPerTick = blocks; }

    public double getMaxRange() { return maxRange; }
    public void setMaxRange(double range) { this.maxRange = range; }

    public boolean isAutoReplant() { return autoReplant; }
    public void setAutoReplant(boolean replant) { this.autoReplant = replant; }

    public boolean isOnlyGrown() { return onlyGrown; }
    public void setOnlyGrown(boolean onlyGrown) { this.onlyGrown = onlyGrown; }

    public boolean isRotateHead() { return rotateHead; }
    public void setRotateHead(boolean rotate) { this.rotateHead = rotate; }

    public boolean isSwingArm() { return swingArm; }
    public void setSwingArm(boolean swing) { this.swingArm = swing; }

    public boolean isSilentMode() { return silentMode; }
    public void setSilentMode(boolean silent) { this.silentMode = silent; }

    public boolean isAntiCheat() { return antiCheat; }
    public void setAntiCheat(boolean antiCheat) { this.antiCheat = antiCheat; }

    public RegionManager getRegionManager() { return regionManager; }

    public int getBlocksBroken() { return blocksBroken; }
    public int getBlocksPlanted() { return blocksPlanted; }
    public int getItemsCollected() { return itemsCollected; }

    public BlockPos getCurrentTarget() { return currentTarget; }
    public List<BlockPos> getGrownWarts() { return new ArrayList<>(grownWarts); }

    public String getStatus() {
        if (!enabled) return "Disabled";
        if (!farming) return "Idle";
        return "Farming";
    }
}
