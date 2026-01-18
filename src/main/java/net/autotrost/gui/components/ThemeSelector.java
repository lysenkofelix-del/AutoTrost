package net.autotrost.gui.components;

import net.autotrost.gui.themes.Theme;
import net.autotrost.util.RenderUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;

import java.awt.Color;
import java.util.function.Consumer;

/**
 * Селектор тем для GUI
 */
public class ThemeSelector implements Drawable, Element {
    private int x, y, width, height;
    private Theme currentTheme;
    private final Consumer<Theme> onThemeChange;

    private float hoverProgress = 0;
    private int hoveredTheme = -1;

    public ThemeSelector(int x, int y, int width, int height, Theme initialTheme, Consumer<Theme> onThemeChange) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.currentTheme = initialTheme;
        this.onThemeChange = onThemeChange;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        updateAnimation(delta, mouseX, mouseY);

        // Рендерим заголовок
        renderTitle(context);

        // Рендерим опции тем
        renderThemeOptions(context, mouseX, mouseY);
    }

    private void updateAnimation(float delta, int mouseX, int mouseY) {
        int themeIndex = getHoveredThemeIndex(mouseX, mouseY);
        float targetProgress = (themeIndex != -1) ? 1.0f : 0.0f;
        hoverProgress += (targetProgress - hoverProgress) * 0.2f;
        hoveredTheme = themeIndex;
    }

    private void renderTitle(DrawContext context) {
        context.drawText(
            MinecraftClient.getInstance().textRenderer,
            "Theme:",
            x, y,
            currentTheme.getText().getRGB(),
            false
        );
    }

    private void renderThemeOptions(DrawContext context, int mouseX, int mouseY) {
        Theme[] themes = Theme.values();
        int optionY = y + 15;
        int optionHeight = 25;

        for (int i = 0; i < themes.length; i++) {
            Theme theme = themes[i];
            boolean isSelected = theme == currentTheme;
            boolean isHovered = i == hoveredTheme;

            renderThemeOption(context, theme, x, optionY, width, optionHeight, isSelected, isHovered);
            optionY += optionHeight + 5;
        }
    }

    private void renderThemeOption(DrawContext context, Theme theme, int x, int y, int width, int height,
                                   boolean isSelected, boolean isHovered) {
        // Фон опции
        Color bgColor = isSelected ?
            Theme.withAlpha(theme.getAccent(), 100) :
            Theme.withAlpha(currentTheme.getSecondary(), 50);

        if (isHovered && !isSelected) {
            bgColor = Theme.withAlpha(theme.getAccent(), (int) (50 * hoverProgress));
        }

        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            x, y, width, height,
            4,
            bgColor
        );

        // Цветной индикатор темы
        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            x + 5, y + 5,
            15, 15,
            3,
            theme.getAccent()
        );

        // Название темы
        Color textColor = isSelected ? theme.getHighlight() : currentTheme.getText();

        context.drawText(
            MinecraftClient.getInstance().textRenderer,
            theme.getDisplayName(),
            x + 25, y + (height - 8) / 2,
            textColor.getRGB(),
            false
        );

        // Индикатор выбора
        if (isSelected) {
            RenderUtils.drawRect(
                context.getMatrices(),
                x + width - 15, y + (height - 10) / 2,
                10, 10,
                theme.getHighlight()
            );
        }
    }

    private int getHoveredThemeIndex(int mouseX, int mouseY) {
        if (mouseX < x || mouseX > x + width) return -1;

        int optionY = y + 15;
        int optionHeight = 25;
        Theme[] themes = Theme.values();

        for (int i = 0; i < themes.length; i++) {
            if (mouseY >= optionY && mouseY < optionY + optionHeight) {
                return i;
            }
            optionY += optionHeight + 5;
        }

        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int themeIndex = getHoveredThemeIndex((int) mouseX, (int) mouseY);
        if (themeIndex != -1) {
            currentTheme = Theme.values()[themeIndex];
            onThemeChange.accept(currentTheme);
            return true;
        }
        return false;
    }

    @Override
    public void setFocused(boolean focused) {}

    @Override
    public boolean isFocused() { return false; }

    public int getHeight() {
        return 15 + (Theme.values().length * 30);
    }

    public void setCurrentTheme(Theme theme) {
        this.currentTheme = theme;
    }
}
