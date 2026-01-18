package net.autotrost.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Утилита для отправки пакетов на сервер
 * Все действия выполняются через пакеты для обхода античитов
 */
public class PacketUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    /**
     * Отправляет пакет на сервер
     */
    public static void sendPacket(Packet<?> packet) {
        if (mc.player != null && mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(packet);
        }
    }

    /**
     * Отправляет пакет начала ломания блока
     */
    public static void startBreakBlock(BlockPos pos, Direction direction) {
        sendPacket(new PlayerActionC2SPacket(
            PlayerActionC2SPacket.Action.START_DESTROY_BLOCK,
            pos,
            direction
        ));
    }

    /**
     * Отправляет пакет окончания ломания блока
     */
    public static void stopBreakBlock(BlockPos pos, Direction direction) {
        sendPacket(new PlayerActionC2SPacket(
            PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK,
            pos,
            direction
        ));
    }

    /**
     * Отправляет пакет отмены ломания блока
     */
    public static void abortBreakBlock(BlockPos pos, Direction direction) {
        sendPacket(new PlayerActionC2SPacket(
            PlayerActionC2SPacket.Action.ABORT_DESTROY_BLOCK,
            pos,
            direction
        ));
    }

    /**
     * Ломает блок мгновенно (для блоков с нулевой твердостью)
     */
    public static void instantBreakBlock(BlockPos pos, Direction direction) {
        startBreakBlock(pos, direction);
        stopBreakBlock(pos, direction);
    }

    /**
     * Размещает блок
     */
    public static void placeBlock(BlockPos pos, Direction direction, Hand hand) {
        Vec3d hitVec = Vec3d.ofCenter(pos).add(Vec3d.of(direction.getVector()).multiply(0.5));
        BlockHitResult hitResult = new BlockHitResult(hitVec, direction, pos, false);

        sendPacket(new PlayerInteractBlockC2SPacket(hand, hitResult, 0));
    }

    /**
     * Размещает блок на верхней стороне (для посадки нароста)
     */
    public static void placeBlockOnTop(BlockPos pos, Hand hand) {
        placeBlock(pos, Direction.UP, hand);
    }

    /**
     * Отправляет пакет свинга руки
     */
    public static void swingHand(Hand hand) {
        sendPacket(new HandSwingC2SPacket(hand));
    }

    /**
     * Переключает слот в хотбаре
     */
    public static void switchSlot(int slot) {
        if (slot >= 0 && slot < 9) {
            sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    /**
     * Отправляет пакет поворота головы
     */
    public static void sendRotation(float yaw, float pitch) {
        if (mc.player == null) return;

        sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
            yaw,
            pitch,
            mc.player.isOnGround()
        ));
    }

    /**
     * Отправляет пакет позиции и поворота
     */
    public static void sendPositionAndRotation(double x, double y, double z, float yaw, float pitch) {
        if (mc.player == null) return;

        sendPacket(new PlayerMoveC2SPacket.Full(
            x, y, z,
            yaw, pitch,
            mc.player.isOnGround()
        ));
    }

    /**
     * Отправляет пакет только позиции
     */
    public static void sendPosition(double x, double y, double z) {
        if (mc.player == null) return;

        sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
            x, y, z,
            mc.player.isOnGround()
        ));
    }
}
