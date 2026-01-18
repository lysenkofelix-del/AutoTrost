package net.autotrost.gui.components;

import net.autotrost.gui.themes.Theme;
import net.autotrost.util.RenderUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.text.Text;

import java.awt.Color;

/**
 * Кастомный чекбокс с плавной анимацией переключения
 */
public class CustomCheckbox extends CheckboxWidget {
    private final Theme theme;
    private float checkProgress = 0;
    private float hoverProgress = 0;
    private boolean isHovered = false;

    public CustomCheckbox(int x, int y, int width, int height, Text message, boolean checked, Theme theme) {
        super(x, y, width, height, message, checked, false);
        this.theme = theme;
        this.checkProgress = checked ? 1.0f : 0.0f;
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        // Обновляем анимацию
        updateAnimation(delta);

        // Проверяем наведение
        isHovered = mouseX >= getX() && mouseX < getX() + getWidth() &&
                    mouseY >= getY() && mouseY < getY() + getHeight();

        // Рендерим чекбокс
        renderCheckbox(context, mouseX, mouseY);
        renderLabel(context);
    }

    /**
     * Обновляет анимацию
     */
    private void updateAnimation(float delta) {
        // Анимация состояния checked
        float targetCheck = isChecked() ? 1.0f : 0.0f;
        checkProgress += (targetCheck - checkProgress) * 0.2f;

        // Анимация наведения
        float targetHover = isHovered ? 1.0f : 0.0f;
        hoverProgress += (targetHover - hoverProgress) * 0.25f;
    }

    /**
     * Рендерит сам чекбокс
     */
    private void renderCheckbox(DrawContext context, int mouseX, int mouseY) {
        int boxSize = 18;
        int boxX = getX();
        int boxY = getY() + (getHeight() - boxSize) / 2;

        // Фон чекбокса
        Color bgColor = checkProgress > 0 ?
            Theme.lerp(theme.getSecondary(), theme.getAccent(), checkProgress) :
            theme.getSecondary();

        if (hoverProgress > 0 && checkProgress < 0.5f) {
            bgColor = Theme.lighten(bgColor, hoverProgress * 0.1f);
        }

        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            boxX, boxY,
            boxSize, boxSize,
            4,
            bgColor
        );

        // Обводка
        Color borderColor = checkProgress > 0 ?
            theme.getHighlight() :
            Theme.darken(theme.getSecondary(), 0.3f);

        if (hoverProgress > 0) {
            borderColor = Theme.lerp(borderColor, theme.getHighlight(), hoverProgress * 0.5f);
        }

        drawBorder(context, boxX, boxY, boxSize, borderColor);

        // Галочка (анимированная)
        if (checkProgress > 0) {
            renderCheckmark(context, boxX, boxY, boxSize);
        }
    }

    /**
     * Рисует обводку чекбокса
     */
    private void drawBorder(DrawContext context, int x, int y, int size, Color color) {
        // Верх
        RenderUtils.drawRect(context.getMatrices(), x, y, size, 1, color);
        // Низ
        RenderUtils.drawRect(context.getMatrices(), x, y + size - 1, size, 1, color);
        // Лево
        RenderUtils.drawRect(context.getMatrices(), x, y, 1, size, color);
        // Право
        RenderUtils.drawRect(context.getMatrices(), x + size - 1, y, 1, size, color);
    }

    /**
     * Рендерит галочку
     */
    private void renderCheckmark(DrawContext context, int boxX, int boxY, int boxSize) {
        Color checkColor = Theme.lighten(theme.getText(), 0.2f);

        // Масштабируем галочку по прогрессу анимации
        int centerX = boxX + boxSize / 2;
        int centerY = boxY + boxSize / 2;

        int size = (int) (boxSize * 0.6f * checkProgress);

        // Простая галочка (упрощенная)
        // Левая часть
        RenderUtils.drawRect(
            context.getMatrices(),
            centerX - size / 3,
            centerY,
            2,
            size / 2,
            checkColor
        );

        // Правая часть
        RenderUtils.drawRect(
            context.getMatrices(),
            centerX - size / 3,
            centerY + size / 2 - 2,
            size / 2,
            2,
            checkColor
        );

        RenderUtils.drawRect(
            context.getMatrices(),
            centerX + size / 6,
            centerY - size / 4,
            2,
            size / 2,
            checkColor
        );
    }

    /**
     * Рендерит текст
     */
    private void renderLabel(DrawContext context) {
        int textX = getX() + 24;
        int textY = getY() + (getHeight() - 8) / 2;

        Color textColor = theme.getText();
        if (hoverProgress > 0) {
            textColor = Theme.lerp(textColor, theme.getHighlight(), hoverProgress * 0.3f);
        }

        context.drawText(
            MinecraftClient.getInstance().textRenderer,
            getMessage(),
            textX,
            textY,
            textColor.getRGB(),
            false
        );
    }
}
