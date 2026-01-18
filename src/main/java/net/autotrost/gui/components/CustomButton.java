package net.autotrost.gui.components;

import net.autotrost.gui.themes.Theme;
import net.autotrost.util.RenderUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Кастомная кнопка с ripple эффектом и плавными анимациями
 */
public class CustomButton extends ButtonWidget {
    private final Theme theme;
    private float hoverProgress = 0;
    private float pressProgress = 0;
    private boolean isHovered = false;

    // Ripple эффект
    private final List<RippleEffect> ripples = new ArrayList<>();

    private static class RippleEffect {
        float x, y;
        float progress;
        float maxRadius;

        RippleEffect(float x, float y, float maxRadius) {
            this.x = x;
            this.y = y;
            this.progress = 0;
            this.maxRadius = maxRadius;
        }

        void update() {
            progress += 0.05f;
        }

        boolean isFinished() {
            return progress >= 1.0f;
        }
    }

    public CustomButton(int x, int y, int width, int height, Text message, PressAction onPress, Theme theme) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION_SUPPLIER);
        this.theme = theme;
    }

    @Override
    public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        // Обновляем анимацию
        updateAnimation(delta);

        // Проверяем наведение
        isHovered = mouseX >= getX() && mouseX < getX() + getWidth() &&
                    mouseY >= getY() && mouseY < getY() + getHeight();

        // Рендерим кнопку
        renderBackground(context);
        renderRipples(context);
        renderText(context);
    }

    /**
     * Обновляет анимацию
     */
    private void updateAnimation(float delta) {
        // Анимация наведения
        float targetHover = (isHovered && active) ? 1.0f : 0.0f;
        hoverProgress += (targetHover - hoverProgress) * 0.2f;

        // Анимация нажатия
        pressProgress *= 0.8f;

        // Обновляем ripple эффекты
        Iterator<RippleEffect> iterator = ripples.iterator();
        while (iterator.hasNext()) {
            RippleEffect ripple = iterator.next();
            ripple.update();
            if (ripple.isFinished()) {
                iterator.remove();
            }
        }
    }

    /**
     * Рендерит фон кнопки
     */
    private void renderBackground(DrawContext context) {
        Color bgColor = theme.getSecondary();

        if (!active) {
            bgColor = Theme.darken(bgColor, 0.5f);
        } else if (hoverProgress > 0) {
            bgColor = Theme.lerp(bgColor, theme.getAccent(), hoverProgress * 0.3f);
        }

        if (pressProgress > 0) {
            bgColor = Theme.lighten(bgColor, pressProgress * 0.2f);
        }

        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            getX(), getY(),
            getWidth(), getHeight(),
            6,
            bgColor
        );

        // Обводка при наведении
        if (hoverProgress > 0 && active) {
            Color borderColor = Theme.withAlpha(
                theme.getHighlight(),
                (int) (150 * hoverProgress)
            );

            drawBorder(context, borderColor);
        }

        // Тень при наведении (эффект подъема)
        if (hoverProgress > 0 && active) {
            Color shadowColor = Theme.withAlpha(
                Color.BLACK,
                (int) (30 * hoverProgress)
            );

            RenderUtils.drawRoundedRect(
                context.getMatrices(),
                getX(), getY() + getHeight(),
                getWidth(), (int) (3 * hoverProgress),
                6,
                shadowColor
            );
        }
    }

    /**
     * Рисует обводку
     */
    private void drawBorder(DrawContext context, Color color) {
        int thickness = 2;

        // Верх
        RenderUtils.drawRect(context.getMatrices(), getX(), getY(), getWidth(), thickness, color);
        // Низ
        RenderUtils.drawRect(context.getMatrices(), getX(), getY() + getHeight() - thickness, getWidth(), thickness, color);
        // Лево
        RenderUtils.drawRect(context.getMatrices(), getX(), getY(), thickness, getHeight(), color);
        // Право
        RenderUtils.drawRect(context.getMatrices(), getX() + getWidth() - thickness, getY(), thickness, getHeight(), color);
    }

    /**
     * Рендерит ripple эффекты
     */
    private void renderRipples(DrawContext context) {
        for (RippleEffect ripple : ripples) {
            float radius = ripple.maxRadius * ripple.progress;
            int alpha = (int) (100 * (1 - ripple.progress));

            Color rippleColor = Theme.withAlpha(theme.getHighlight(), alpha);

            // Рисуем круг ripple (упрощенная версия - квадрат)
            int size = (int) (radius * 2);
            RenderUtils.drawRoundedRect(
                context.getMatrices(),
                (int) ripple.x - size / 2,
                (int) ripple.y - size / 2,
                size, size,
                size / 2,
                rippleColor
            );
        }
    }

    /**
     * Рендерит текст
     */
    private void renderText(DrawContext context) {
        Color textColor = theme.getText();

        if (!active) {
            textColor = Theme.darken(textColor, 0.5f);
        } else if (hoverProgress > 0) {
            textColor = Theme.lerp(textColor, theme.getHighlight(), hoverProgress * 0.4f);
        }

        int textWidth = MinecraftClient.getInstance().textRenderer.getWidth(getMessage());
        int textX = getX() + (getWidth() - textWidth) / 2;
        int textY = getY() + (getHeight() - 8) / 2;

        // Эффект нажатия - сдвигаем текст вниз
        if (pressProgress > 0) {
            textY += (int) (2 * pressProgress);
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

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(mouseX, mouseY);

        // Запускаем анимацию нажатия
        pressProgress = 1.0f;

        // Добавляем ripple эффект
        float rippleX = (float) (mouseX - getX());
        float rippleY = (float) (mouseY - getY());
        float maxRadius = Math.max(getWidth(), getHeight());

        ripples.add(new RippleEffect(
            getX() + rippleX,
            getY() + rippleY,
            maxRadius
        ));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (active && clicked(mouseX, mouseY)) {
            onClick(mouseX, mouseY);
            return true;
        }
        return false;
    }
}
