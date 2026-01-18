package net.autotrost.gui;

import net.autotrost.gui.components.*;
import net.autotrost.gui.themes.Theme;
import net.autotrost.module.farm.AutoNetherWartModule;
import net.autotrost.region.FarmRegion;
import net.autotrost.util.RenderUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.awt.Color;

/**
 * Главный экран GUI для модуля AutoNetherWart
 *
 * Красивый интерфейс с:
 * - Статистикой фарма
 * - Настройками слайдеров
 * - Чекбоксами опций
 * - Редактором регионов
 * - Селектором тем
 */
public class AutoNetherWartScreen extends Screen {
    private final AutoNetherWartModule module;
    private Theme currentTheme = Theme.NETHER_DARK;

    // GUI компоненты
    private CustomSlider breakDelaySlider;
    private CustomSlider placeDelaySlider;
    private CustomSlider blocksPerTickSlider;
    private CustomSlider rangeSlider;

    private CustomCheckbox autoReplantCheckbox;
    private CustomCheckbox onlyGrownCheckbox;
    private CustomCheckbox rotateHeadCheckbox;
    private CustomCheckbox silentModeCheckbox;
    private CustomCheckbox swingArmCheckbox;
    private CustomCheckbox antiCheatCheckbox;

    private CustomButton startButton;
    private CustomButton resetButton;
    private CustomButton setPos1Button;
    private CustomButton setPos2Button;
    private CustomButton toggleRadiusButton;

    private ThemeSelector themeSelector;

    // Позиции и размеры
    private int windowX, windowY;
    private int windowWidth = 500;
    private int windowHeight = 600;

    public AutoNetherWartScreen(AutoNetherWartModule module) {
        super(Text.literal("Auto Nether Wart"));
        this.module = module;
    }

    @Override
    protected void init() {
        super.init();

        // Центрируем окно
        windowX = (width - windowWidth) / 2;
        windowY = (height - windowHeight) / 2;

        // Инициализируем компоненты
        initSliders();
        initCheckboxes();
        initButtons();
        initThemeSelector();
    }

    /**
     * Инициализирует слайдеры настроек
     */
    private void initSliders() {
        int sliderX = windowX + 20;
        int sliderY = windowY + 180;
        int sliderWidth = 200;
        int sliderHeight = 20;
        int sliderSpacing = 30;

        // Break Delay
        breakDelaySlider = new CustomSlider(
            sliderX, sliderY,
            sliderWidth, sliderHeight,
            "Break Delay",
            50, 500, module.getBreakDelay(),
            currentTheme,
            CustomSlider.MS_FORMATTER
        );
        addDrawableChild(breakDelaySlider);

        // Place Delay
        placeDelaySlider = new CustomSlider(
            sliderX, sliderY + sliderSpacing,
            sliderWidth, sliderHeight,
            "Place Delay",
            50, 500, module.getPlaceDelay(),
            currentTheme,
            CustomSlider.MS_FORMATTER
        );
        addDrawableChild(placeDelaySlider);

        // Blocks/Tick
        blocksPerTickSlider = new CustomSlider(
            sliderX, sliderY + sliderSpacing * 2,
            sliderWidth, sliderHeight,
            "Blocks/Tick",
            1, 10, module.getBlocksPerTick(),
            currentTheme,
            CustomSlider.INT_FORMATTER
        );
        addDrawableChild(blocksPerTickSlider);

        // Range
        rangeSlider = new CustomSlider(
            sliderX, sliderY + sliderSpacing * 3,
            sliderWidth, sliderHeight,
            "Range",
            1.0, 6.0, module.getMaxRange(),
            currentTheme,
            CustomSlider.FLOAT_FORMATTER
        );
        addDrawableChild(rangeSlider);
    }

    /**
     * Инициализирует чекбоксы опций
     */
    private void initCheckboxes() {
        int checkboxX = windowX + 20;
        int checkboxY = windowY + 320;
        int checkboxWidth = 200;
        int checkboxHeight = 20;
        int checkboxSpacing = 25;

        // Первая колонка
        autoReplantCheckbox = new CustomCheckbox(
            checkboxX, checkboxY,
            checkboxWidth, checkboxHeight,
            Text.literal("Auto Replant"),
            module.isAutoReplant(),
            currentTheme
        );
        addDrawableChild(autoReplantCheckbox);

        onlyGrownCheckbox = new CustomCheckbox(
            checkboxX, checkboxY + checkboxSpacing,
            checkboxWidth, checkboxHeight,
            Text.literal("Only Grown"),
            module.isOnlyGrown(),
            currentTheme
        );
        addDrawableChild(onlyGrownCheckbox);

        rotateHeadCheckbox = new CustomCheckbox(
            checkboxX, checkboxY + checkboxSpacing * 2,
            checkboxWidth, checkboxHeight,
            Text.literal("Rotate Head"),
            module.isRotateHead(),
            currentTheme
        );
        addDrawableChild(rotateHeadCheckbox);

        // Вторая колонка
        int checkboxX2 = checkboxX + 230;

        swingArmCheckbox = new CustomCheckbox(
            checkboxX2, checkboxY,
            checkboxWidth, checkboxHeight,
            Text.literal("Swing Arm"),
            module.isSwingArm(),
            currentTheme
        );
        addDrawableChild(swingArmCheckbox);

        silentModeCheckbox = new CustomCheckbox(
            checkboxX2, checkboxY + checkboxSpacing,
            checkboxWidth, checkboxHeight,
            Text.literal("Silent Mode"),
            module.isSilentMode(),
            currentTheme
        );
        addDrawableChild(silentModeCheckbox);

        antiCheatCheckbox = new CustomCheckbox(
            checkboxX2, checkboxY + checkboxSpacing * 2,
            checkboxWidth, checkboxHeight,
            Text.literal("Anti-Cheat Bypass"),
            module.isAntiCheat(),
            currentTheme
        );
        addDrawableChild(antiCheatCheckbox);
    }

    /**
     * Инициализирует кнопки
     */
    private void initButtons() {
        int buttonWidth = 120;
        int buttonHeight = 30;
        int buttonY = windowY + windowHeight - 50;

        // Start/Stop кнопка
        startButton = new CustomButton(
            windowX + windowWidth / 2 - buttonWidth - 10,
            buttonY,
            buttonWidth, buttonHeight,
            Text.literal(module.isEnabled() ? "STOP" : "START"),
            button -> {
                module.toggle();
                startButton.setMessage(Text.literal(module.isEnabled() ? "STOP" : "START"));
            },
            currentTheme
        );
        addDrawableChild(startButton);

        // Reset кнопка
        resetButton = new CustomButton(
            windowX + windowWidth / 2 + 10,
            buttonY,
            buttonWidth, buttonHeight,
            Text.literal("RESET"),
            button -> module.resetStats(),
            currentTheme
        );
        addDrawableChild(resetButton);

        // Кнопки для установки позиций
        int regionButtonY = windowY + 430;

        setPos1Button = new CustomButton(
            windowX + 20,
            regionButtonY,
            100, 25,
            Text.literal("Set Pos1"),
            button -> setPosition1(),
            currentTheme
        );
        addDrawableChild(setPos1Button);

        setPos2Button = new CustomButton(
            windowX + 130,
            regionButtonY,
            100, 25,
            Text.literal("Set Pos2"),
            button -> setPosition2(),
            currentTheme
        );
        addDrawableChild(setPos2Button);

        toggleRadiusButton = new CustomButton(
            windowX + 240,
            regionButtonY,
            120, 25,
            Text.literal("Toggle Mode"),
            button -> toggleRegionMode(),
            currentTheme
        );
        addDrawableChild(toggleRadiusButton);
    }

    /**
     * Инициализирует селектор тем
     */
    private void initThemeSelector() {
        themeSelector = new ThemeSelector(
            windowX + 320,
            windowY + 480,
            150, 100,
            currentTheme,
            theme -> {
                currentTheme = theme;
                // Переинициализируем GUI с новой темой
                clearChildren();
                init();
            }
        );
        addDrawable(themeSelector);
        addSelectableChild(themeSelector);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Рендерим фон
        renderBackground(context, mouseX, mouseY, delta);

        // Рендерим главное окно
        renderMainWindow(context);

        // Рендерим заголовок
        renderHeader(context);

        // Рендерим статистику
        renderStatistics(context);

        // Рендерим секцию настроек
        renderSettingsSection(context);

        // Рендерим секцию регионов
        renderRegionSection(context);

        // Рендерим все дочерние компоненты
        super.render(context, mouseX, mouseY, delta);

        // Обновляем значения из слайдеров
        updateModuleSettings();
    }

    /**
     * Рендерит фон экрана
     */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Полупрозрачный темный фон
        RenderUtils.drawRect(
            context.getMatrices(),
            0, 0,
            width, height,
            new Color(0, 0, 0, 150)
        );
    }

    /**
     * Рендерит главное окно
     */
    private void renderMainWindow(DrawContext context) {
        // Основной фон окна
        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            windowX, windowY,
            windowWidth, windowHeight,
            10,
            currentTheme.getBackground()
        );

        // Обводка
        Color borderColor = currentTheme.getAccent();
        drawWindowBorder(context, borderColor);
    }

    /**
     * Рисует обводку окна
     */
    private void drawWindowBorder(DrawContext context, Color color) {
        int thickness = 2;

        RenderUtils.drawRect(context.getMatrices(), windowX, windowY, windowWidth, thickness, color);
        RenderUtils.drawRect(context.getMatrices(), windowX, windowY + windowHeight - thickness, windowWidth, thickness, color);
        RenderUtils.drawRect(context.getMatrices(), windowX, windowY, thickness, windowHeight, color);
        RenderUtils.drawRect(context.getMatrices(), windowX + windowWidth - thickness, windowY, thickness, windowHeight, color);
    }

    /**
     * Рендерит заголовок
     */
    private void renderHeader(DrawContext context) {
        // Фон заголовка
        RenderUtils.drawGradient(
            context.getMatrices(),
            windowX, windowY,
            windowWidth, 40,
            currentTheme.getAccent(),
            Theme.darken(currentTheme.getAccent(), 0.3f)
        );

        // Иконка (эмодзи нароста)
        context.drawText(
            textRenderer,
            "🌿",
            windowX + 10,
            windowY + 12,
            Color.WHITE.getRGB(),
            false
        );

        // Заголовок
        context.drawText(
            textRenderer,
            "Auto Nether Wart",
            windowX + 35,
            windowY + 15,
            Color.WHITE.getRGB(),
            true
        );

        // Кнопки управления окном (декоративные)
        int buttonX = windowX + windowWidth - 70;
        int buttonY = windowY + 10;

        context.drawText(textRenderer, "[─]", buttonX, buttonY, Color.WHITE.getRGB(), false);
        context.drawText(textRenderer, "[□]", buttonX + 20, buttonY, Color.WHITE.getRGB(), false);
        context.drawText(textRenderer, "[×]", buttonX + 40, buttonY, Color.WHITE.getRGB(), false);
    }

    /**
     * Рендерит статистику
     */
    private void renderStatistics(DrawContext context) {
        int statX = windowX + 20;
        int statY = windowY + 60;

        // Фон статистики
        RenderUtils.drawRoundedRect(
            context.getMatrices(),
            statX, statY,
            windowWidth - 40, 100,
            6,
            Theme.darken(currentTheme.getBackground(), 0.2f)
        );

        // Заголовок статистики
        context.drawText(
            textRenderer,
            "Status: " + getStatusIcon() + " " + module.getStatus(),
            statX + 10, statY + 10,
            getStatusColor().getRGB(),
            false
        );

        // Статистика
        int lineY = statY + 30;
        context.drawText(textRenderer, "Broken: " + module.getBlocksBroken() + " blocks",
            statX + 10, lineY, currentTheme.getText().getRGB(), false);

        lineY += 15;
        context.drawText(textRenderer, "Planted: " + module.getBlocksPlanted() + " blocks",
            statX + 10, lineY, currentTheme.getText().getRGB(), false);

        lineY += 15;
        module.updateItemCount();
        context.drawText(textRenderer, "Items: " + module.getItemsCollected() + " nether wart",
            statX + 10, lineY, currentTheme.getText().getRGB(), false);
    }

    /**
     * Рендерит секцию настроек
     */
    private void renderSettingsSection(DrawContext context) {
        int sectionX = windowX + 20;
        int sectionY = windowY + 170;

        // Заголовок секции
        drawSectionHeader(context, sectionX, sectionY - 10, "SETTINGS");
    }

    /**
     * Рендерит секцию регионов
     */
    private void renderRegionSection(DrawContext context) {
        int sectionX = windowX + 20;
        int sectionY = windowY + 400;

        // Заголовок секции
        drawSectionHeader(context, sectionX, sectionY - 10, "REGION");

        // Информация о регионе
        FarmRegion region = module.getRegionManager().getActiveRegion();
        if (region != null) {
            int infoY = sectionY + 15;

            if (region.isUseRadius()) {
                context.drawText(textRenderer, "Mode: Radius (" + region.getRadius() + " blocks)",
                    sectionX, infoY, currentTheme.getText().getRGB(), false);
            } else {
                context.drawText(textRenderer, "Mode: Two Points",
                    sectionX, infoY, currentTheme.getText().getRGB(), false);

                infoY += 15;
                if (region.getPos1() != null) {
                    context.drawText(textRenderer,
                        String.format("Pos1: X:%d Y:%d Z:%d",
                            region.getPos1().getX(), region.getPos1().getY(), region.getPos1().getZ()),
                        sectionX, infoY, currentTheme.getText().getRGB(), false);
                }

                infoY += 15;
                if (region.getPos2() != null) {
                    context.drawText(textRenderer,
                        String.format("Pos2: X:%d Y:%d Z:%d",
                            region.getPos2().getX(), region.getPos2().getY(), region.getPos2().getZ()),
                        sectionX, infoY, currentTheme.getText().getRGB(), false);
                }
            }
        } else {
            context.drawText(textRenderer, "No region selected",
                sectionX, sectionY + 15, Color.RED.getRGB(), false);
        }
    }

    /**
     * Рисует заголовок секции
     */
    private void drawSectionHeader(DrawContext context, int x, int y, String text) {
        // Линия слева
        RenderUtils.drawRect(
            context.getMatrices(),
            x, y + 5,
            50, 1,
            currentTheme.getAccent()
        );

        // Текст
        context.drawText(
            textRenderer,
            text,
            x + 55, y,
            currentTheme.getAccent().getRGB(),
            true
        );

        // Линия справа
        RenderUtils.drawRect(
            context.getMatrices(),
            x + 55 + textRenderer.getWidth(text) + 5, y + 5,
            windowWidth - 120 - textRenderer.getWidth(text), 1,
            currentTheme.getAccent()
        );
    }

    /**
     * Обновляет настройки модуля из GUI
     */
    private void updateModuleSettings() {
        module.setBreakDelay((int) breakDelaySlider.getValue());
        module.setPlaceDelay((int) placeDelaySlider.getValue());
        module.setBlocksPerTick((int) blocksPerTickSlider.getValue());
        module.setMaxRange(rangeSlider.getValue());

        module.setAutoReplant(autoReplantCheckbox.isChecked());
        module.setOnlyGrown(onlyGrownCheckbox.isChecked());
        module.setRotateHead(rotateHeadCheckbox.isChecked());
        module.setSwingArm(swingArmCheckbox.isChecked());
        module.setSilentMode(silentModeCheckbox.isChecked());
        module.setAntiCheat(antiCheatCheckbox.isChecked());
    }

    /**
     * Получает иконку статуса
     */
    private String getStatusIcon() {
        if (!module.isEnabled()) return "○";
        if (module.isFarming()) return "●";
        return "◐";
    }

    /**
     * Получает цвет статуса
     */
    private Color getStatusColor() {
        if (!module.isEnabled()) return Color.GRAY;
        if (module.isFarming()) return Color.GREEN;
        return Color.YELLOW;
    }

    /**
     * Устанавливает первую позицию региона
     */
    private void setPosition1() {
        if (client != null && client.player != null) {
            FarmRegion region = module.getRegionManager().getActiveRegion();
            if (region == null) {
                region = new FarmRegion("Farm 1");
                module.getRegionManager().addRegion(region);
            }
            region.setPos1(client.player.getBlockPos());
        }
    }

    /**
     * Устанавливает вторую позицию региона
     */
    private void setPosition2() {
        if (client != null && client.player != null) {
            FarmRegion region = module.getRegionManager().getActiveRegion();
            if (region == null) {
                region = new FarmRegion("Farm 1");
                module.getRegionManager().addRegion(region);
            }
            region.setPos2(client.player.getBlockPos());
        }
    }

    /**
     * Переключает режим региона (радиус/два угла)
     */
    private void toggleRegionMode() {
        FarmRegion region = module.getRegionManager().getActiveRegion();
        if (region != null) {
            region.setUseRadius(!region.isUseRadius());
        }
    }

    @Override
    public boolean shouldPause() {
        return false; // Не ставим игру на паузу
    }
}
