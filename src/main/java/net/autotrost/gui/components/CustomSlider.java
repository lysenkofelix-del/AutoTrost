package net.autotrost.gui.components;

import net.autotrost.gui.themes.Theme;
import net.autotrost.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.awt.Color;

/**
 * Кастомный слайдер с анимацией и красивым дизайном
 */
public class CustomSlider extends SliderWidget {
    private final String label;
    private final double minValue;
    private final double maxValue;
    private final Theme theme;
    private final ValueFormatter formatter;

    private float animatedValue = 0;
    private boolean isHovered = false;
    private float hoverProgress = 0;

    public interface ValueFormatter {
        String format(double value);
    }

    public CustomSlider(int x, int y, int width, int height, String label,
                        double minValue, double maxValue, double initialValue,
                        Theme theme, ValueFormatter formatter) {
        super(x, y, width, height, Text.literal(label), (initialValue - minValue) / (maxValue - minValue));
        this.label = label;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.theme = theme;
        this.formatter = formatter;
        this.animatedValue = (float) this.value;
    }

    /**
     * Получает текущее значение слайдера
     */
    public double getValue() {
        return minValue + (maxValue - minValue) * value;
    }

    /**
     * Устанавливает значение слайдера
     */
    public void setValue(double newValue) {
        this.value = (newValue - minValue) / (maxValue - minValue);
        this.animatedValue = (float) this.value;
    }

    @Override
    protected void updateMessage() {
        setMessage(Text.literal(label + " " + formatter.format(getValue())));
    }

    @Override
    protected void applyValue() {
        // Вызывается при изменении значения
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        // Обновляем анимацию
        updateAnimation(delta);

        // Проверяем наведение
        isHovered = mouseX >= getX() && mouseX < getX() + getWidth() &&
                    mouseY >= getY() && mouseY < getY() + getHeight();

        // Рендерим слайдер
        renderBackground(context);
        renderProgress(context);
        renderHandle(context);
        renderLabel(context);
    }

    /**
     * Обновляет анимацию
     */
    private void updateAnimation(float delta) {
        // Плавная анимация значения
        float speed = 0.15f;
        animatedValue += ((float) value - animatedValue) * speed;

        // Анимация наведения
        float targetHover = isHovered ? 1.0f : 0.0f;
        hoverProgress += (targetHover - hoverProgress) * 0.2f;
    }

    /**
     * Рендерит фон слайдера
     */
    private void renderBackground(DrawContext context) {
        Color bgColor = Theme.darken(theme.getSecondary(), 0.3f);

        if (hoverProgress > 0) {
            bgColor = Theme.lerp(bgColor, theme.getSecondary(), hoverProgress);
        }

        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            getX(), getY() + getHeight() / 2 - 2,
            getWidth(), 4,
            2,
            bgColor
        );
    }

    /**
     * Рендерит заполненную часть (прогресс)
     */
    private void renderProgress(DrawContext context) {
        int progressWidth = (int) (getWidth() * animatedValue);

        Color progressColor = theme.getAccent();
        Color progressColorEnd = Theme.lighten(theme.getAccent(), 0.2f);

        RenderUtils.drawGradient(
            context.getMatrices(),
            getX(), getY() + getHeight() / 2 - 2,
            progressWidth, 4,
            progressColor,
            progressColorEnd
        );
    }

    /**
     * Рендерит ручку слайдера
     */
    private void renderHandle(DrawContext context) {
        int handleX = getX() + (int) (getWidth() * animatedValue);
        int handleY = getY() + getHeight() / 2;

        // Размер ручки (увеличивается при наведении)
        int baseSize = 8;
        int handleSize = (int) (baseSize + hoverProgress * 2);

        // Внешняя обводка
        Color outlineColor = theme.getHighlight();
        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            handleX - handleSize / 2 - 1,
            handleY - handleSize / 2 - 1,
            handleSize + 2,
            handleSize + 2,
            handleSize / 2 + 1,
            Theme.withAlpha(outlineColor, 200)
        );

        // Внутренний круг
        Color handleColor = Theme.lighten(theme.getAccent(), 0.3f);
        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            handleX - handleSize / 2,
            handleY - handleSize / 2,
            handleSize,
            handleSize,
            handleSize / 2,
            handleColor
        );
    }

    /**
     * Рендерит текст
     */
    private void renderLabel(DrawContext context) {
        String text = formatter.format(getValue());
        int textWidth = context.getMatrices().peek().getPositionMatrix() != null ?
            50 : 50; // Примерная ширина

        Color textColor = theme.getText();

        context.drawText(
            context.getMatrices().peek().getPositionMatrix() != null ?
                net.minecraft.client.MinecraftClient.getInstance().textRenderer :
                net.minecraft.client.MinecraftClient.getInstance().textRenderer,
            text,
            getX() + getWidth() + 10,
            getY() + (getHeight() - 8) / 2,
            textColor.getRGB(),
            false
        );
    }

    // Форматтеры для разных типов значений
    public static final ValueFormatter INT_FORMATTER = value -> String.valueOf((int) value);
    public static final ValueFormatter FLOAT_FORMATTER = value -> String.format("%.1f", value);
    public static final ValueFormatter MS_FORMATTER = value -> (int) value + "ms";
    public static final ValueFormatter BLOCKS_FORMATTER = value -> (int) value + " blocks";
}
