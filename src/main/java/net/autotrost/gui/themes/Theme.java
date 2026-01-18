package net.autotrost.gui.themes;

import java.awt.Color;

/**
 * Система тем для GUI модуля AutoNetherWart
 * Поддерживает встроенные темы и кастомные RGB настройки
 */
public enum Theme {
    NETHER_DARK(
        "Nether Dark",
        new Color(30, 20, 25, 240),      // background
        new Color(180, 50, 50),          // accent
        new Color(255, 200, 200),        // text
        new Color(255, 100, 50),         // highlight
        new Color(100, 30, 30)           // secondary
    ),

    SOUL_FIRE(
        "Soul Fire",
        new Color(20, 30, 35, 240),      // background
        new Color(50, 200, 200),         // accent
        new Color(200, 255, 255),        // text
        new Color(100, 255, 255),        // highlight
        new Color(30, 100, 100)          // secondary
    ),

    CRIMSON(
        "Crimson",
        new Color(40, 15, 25, 240),      // background
        new Color(200, 50, 100),         // accent
        new Color(255, 180, 200),        // text
        new Color(255, 80, 120),         // highlight
        new Color(100, 30, 50)           // secondary
    ),

    WARPED(
        "Warped",
        new Color(15, 35, 35, 240),      // background
        new Color(50, 180, 150),         // accent
        new Color(180, 255, 230),        // text
        new Color(100, 255, 200),        // highlight
        new Color(30, 100, 80)           // secondary
    ),

    CUSTOM(
        "Custom RGB",
        new Color(30, 30, 30, 240),      // background (по умолчанию)
        new Color(100, 100, 255),        // accent
        new Color(255, 255, 255),        // text
        new Color(150, 150, 255),        // highlight
        new Color(60, 60, 60)            // secondary
    );

    private final String displayName;
    private Color background;
    private Color accent;
    private Color text;
    private Color highlight;
    private Color secondary;

    Theme(String displayName, Color background, Color accent, Color text, Color highlight, Color secondary) {
        this.displayName = displayName;
        this.background = background;
        this.accent = accent;
        this.text = text;
        this.highlight = highlight;
        this.secondary = secondary;
    }

    // Геттеры
    public String getDisplayName() { return displayName; }
    public Color getBackground() { return background; }
    public Color getAccent() { return accent; }
    public Color getText() { return text; }
    public Color getHighlight() { return highlight; }
    public Color getSecondary() { return secondary; }

    // Сеттеры для кастомной темы
    public void setBackground(Color color) {
        if (this == CUSTOM) this.background = color;
    }

    public void setAccent(Color color) {
        if (this == CUSTOM) this.accent = color;
    }

    public void setText(Color color) {
        if (this == CUSTOM) this.text = color;
    }

    public void setHighlight(Color color) {
        if (this == CUSTOM) this.highlight = color;
    }

    public void setSecondary(Color color) {
        if (this == CUSTOM) this.secondary = color;
    }

    /**
     * Создает новый цвет с измененной прозрачностью
     */
    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    /**
     * Создает градиент между двумя цветами
     */
    public static Color lerp(Color from, Color to, float progress) {
        int r = (int) (from.getRed() + (to.getRed() - from.getRed()) * progress);
        int g = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * progress);
        int b = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * progress);
        int a = (int) (from.getAlpha() + (to.getAlpha() - from.getAlpha()) * progress);
        return new Color(r, g, b, a);
    }

    /**
     * Осветляет цвет на указанный процент
     */
    public static Color lighten(Color color, float percent) {
        int r = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * percent));
        int g = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * percent));
        int b = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * percent));
        return new Color(r, g, b, color.getAlpha());
    }

    /**
     * Затемняет цвет на указанный процент
     */
    public static Color darken(Color color, float percent) {
        int r = (int) (color.getRed() * (1 - percent));
        int g = (int) (color.getGreen() * (1 - percent));
        int b = (int) (color.getBlue() * (1 - percent));
        return new Color(r, g, b, color.getAlpha());
    }
}
