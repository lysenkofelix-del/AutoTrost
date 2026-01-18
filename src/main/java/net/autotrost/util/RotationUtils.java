package net.autotrost.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Утилита для расчета ротации (поворота головы)
 * Используется для имитации реального игрока и обхода античитов
 */
public class RotationUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    /**
     * Класс для хранения ротации (yaw, pitch)
     */
    public static class Rotation {
        public final float yaw;
        public final float pitch;

        public Rotation(float yaw, float pitch) {
            this.yaw = yaw;
            this.pitch = pitch;
        }

        @Override
        public String toString() {
            return String.format("Rotation(yaw=%.2f, pitch=%.2f)", yaw, pitch);
        }
    }

    /**
     * Рассчитывает ротацию для взгляда на блок
     */
    public static Rotation getRotationToBlock(BlockPos pos) {
        if (mc.player == null) return new Rotation(0, 0);

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetPos = Vec3d.ofCenter(pos);

        return getRotation(eyePos, targetPos);
    }

    /**
     * Рассчитывает ротацию для взгляда на вектор
     */
    public static Rotation getRotation(Vec3d from, Vec3d to) {
        double diffX = to.x - from.x;
        double diffY = to.y - from.y;
        double diffZ = to.z - from.z;

        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, diffXZ));

        return new Rotation(
            MathHelper.wrapDegrees(yaw),
            MathHelper.clamp(pitch, -90.0f, 90.0f)
        );
    }

    /**
     * Получает текущую ротацию игрока
     */
    public static Rotation getCurrentRotation() {
        if (mc.player == null) return new Rotation(0, 0);
        return new Rotation(mc.player.getYaw(), mc.player.getPitch());
    }

    /**
     * Плавно интерполирует между двумя ротациями
     */
    public static Rotation interpolate(Rotation from, Rotation to, float progress) {
        // Интерполяция yaw с учетом кругового характера углов
        float yawDiff = MathHelper.wrapDegrees(to.yaw - from.yaw);
        float newYaw = from.yaw + yawDiff * progress;

        // Линейная интерполяция pitch
        float newPitch = from.pitch + (to.pitch - from.pitch) * progress;

        return new Rotation(
            MathHelper.wrapDegrees(newYaw),
            MathHelper.clamp(newPitch, -90.0f, 90.0f)
        );
    }

    /**
     * Рассчитывает разницу между двумя ротациями
     */
    public static float getRotationDifference(Rotation from, Rotation to) {
        float yawDiff = Math.abs(MathHelper.wrapDegrees(to.yaw - from.yaw));
        float pitchDiff = Math.abs(to.pitch - from.pitch);

        return (float) Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
    }

    /**
     * Добавляет случайное отклонение к ротации (для обхода античитов)
     */
    public static Rotation addRandomness(Rotation rotation, float maxDeviation) {
        float randomYaw = (float) (Math.random() * 2 - 1) * maxDeviation;
        float randomPitch = (float) (Math.random() * 2 - 1) * maxDeviation;

        return new Rotation(
            MathHelper.wrapDegrees(rotation.yaw + randomYaw),
            MathHelper.clamp(rotation.pitch + randomPitch, -90.0f, 90.0f)
        );
    }

    /**
     * Проверяет, смотрит ли игрок на блок
     */
    public static boolean isLookingAtBlock(BlockPos pos, float maxAngleDiff) {
        Rotation current = getCurrentRotation();
        Rotation target = getRotationToBlock(pos);

        return getRotationDifference(current, target) <= maxAngleDiff;
    }

    /**
     * Нормализует угол в диапазон [-180, 180]
     */
    public static float wrapDegrees(float angle) {
        return MathHelper.wrapDegrees(angle);
    }

    /**
     * Ограничивает pitch в допустимых пределах [-90, 90]
     */
    public static float clampPitch(float pitch) {
        return MathHelper.clamp(pitch, -90.0f, 90.0f);
    }
}
