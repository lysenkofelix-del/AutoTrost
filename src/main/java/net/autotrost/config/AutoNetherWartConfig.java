package net.autotrost.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import net.autotrost.gui.themes.Theme;
import net.autotrost.module.farm.AutoNetherWartModule;
import net.autotrost.region.FarmRegion;
import net.autotrost.region.RegionManager;
import net.minecraft.util.math.BlockPos;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Система конфигурации для сохранения и загрузки настроек модуля
 * Использует JSON формат
 */
public class AutoNetherWartConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE = "config/autonetherwart.json";

    private final AutoNetherWartModule module;

    public AutoNetherWartConfig(AutoNetherWartModule module) {
        this.module = module;
    }

    /**
     * Сохраняет конфигурацию в файл
     */
    public void save() {
        try {
            // Создаем директорию если не существует
            File configFile = new File(CONFIG_FILE);
            configFile.getParentFile().mkdirs();

            // Создаем JSON объект
            JsonObject root = new JsonObject();
            JsonObject config = new JsonObject();

            // Основные настройки
            config.addProperty("enabled", module.isEnabled());
            config.addProperty("breakDelay", module.getBreakDelay());
            config.addProperty("placeDelay", module.getPlaceDelay());
            config.addProperty("blocksPerTick", module.getBlocksPerTick());
            config.addProperty("range", module.getMaxRange());

            // Опции
            config.addProperty("autoReplant", module.isAutoReplant());
            config.addProperty("onlyGrown", module.isOnlyGrown());
            config.addProperty("rotateHead", module.isRotateHead());
            config.addProperty("swingArm", module.isSwingArm());
            config.addProperty("silentMode", module.isSilentMode());
            config.addProperty("antiCheat", module.isAntiCheat());

            // Тема (по умолчанию NETHER_DARK)
            config.addProperty("theme", "NETHER_DARK");

            // Регионы
            JsonArray regionsArray = new JsonArray();
            for (FarmRegion region : module.getRegionManager().getAllRegions()) {
                JsonObject regionObj = new JsonObject();
                regionObj.addProperty("name", region.getName());
                regionObj.addProperty("useRadius", region.isUseRadius());

                if (region.isUseRadius()) {
                    regionObj.addProperty("radius", region.getRadius());
                } else {
                    if (region.getPos1() != null) {
                        JsonObject pos1 = new JsonObject();
                        pos1.addProperty("x", region.getPos1().getX());
                        pos1.addProperty("y", region.getPos1().getY());
                        pos1.addProperty("z", region.getPos1().getZ());
                        regionObj.add("pos1", pos1);
                    }

                    if (region.getPos2() != null) {
                        JsonObject pos2 = new JsonObject();
                        pos2.addProperty("x", region.getPos2().getX());
                        pos2.addProperty("y", region.getPos2().getY());
                        pos2.addProperty("z", region.getPos2().getZ());
                        regionObj.add("pos2", pos2);
                    }
                }

                regionsArray.add(regionObj);
            }
            config.add("regions", regionsArray);

            // Горячие клавиши (заглушка)
            JsonObject keybinds = new JsonObject();
            keybinds.addProperty("toggle", "R");
            keybinds.addProperty("setPos1", "mouse_right");
            keybinds.addProperty("setPos2", "mouse_left");
            config.add("keybinds", keybinds);

            root.add("autoNetherWart", config);

            // Записываем в файл
            try (FileWriter writer = new FileWriter(configFile)) {
                GSON.toJson(root, writer);
            }

            System.out.println("[AutoNetherWart] Configuration saved to " + CONFIG_FILE);

        } catch (IOException e) {
            System.err.println("[AutoNetherWart] Failed to save configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Загружает конфигурацию из файла
     */
    public void load() {
        try {
            File configFile = new File(CONFIG_FILE);

            if (!configFile.exists()) {
                System.out.println("[AutoNetherWart] Configuration file not found, using defaults");
                return;
            }

            // Читаем JSON
            JsonObject root;
            try (FileReader reader = new FileReader(configFile)) {
                root = GSON.fromJson(reader, JsonObject.class);
            }

            if (root == null || !root.has("autoNetherWart")) {
                System.err.println("[AutoNetherWart] Invalid configuration file");
                return;
            }

            JsonObject config = root.getAsJsonObject("autoNetherWart");

            // Загружаем основные настройки
            if (config.has("enabled")) {
                module.setEnabled(config.get("enabled").getAsBoolean());
            }
            if (config.has("breakDelay")) {
                module.setBreakDelay(config.get("breakDelay").getAsInt());
            }
            if (config.has("placeDelay")) {
                module.setPlaceDelay(config.get("placeDelay").getAsInt());
            }
            if (config.has("blocksPerTick")) {
                module.setBlocksPerTick(config.get("blocksPerTick").getAsInt());
            }
            if (config.has("range")) {
                module.setMaxRange(config.get("range").getAsDouble());
            }

            // Загружаем опции
            if (config.has("autoReplant")) {
                module.setAutoReplant(config.get("autoReplant").getAsBoolean());
            }
            if (config.has("onlyGrown")) {
                module.setOnlyGrown(config.get("onlyGrown").getAsBoolean());
            }
            if (config.has("rotateHead")) {
                module.setRotateHead(config.get("rotateHead").getAsBoolean());
            }
            if (config.has("swingArm")) {
                module.setSwingArm(config.get("swingArm").getAsBoolean());
            }
            if (config.has("silentMode")) {
                module.setSilentMode(config.get("silentMode").getAsBoolean());
            }
            if (config.has("antiCheat")) {
                module.setAntiCheat(config.get("antiCheat").getAsBoolean());
            }

            // Загружаем регионы
            if (config.has("regions")) {
                RegionManager regionManager = module.getRegionManager();
                regionManager.clear();

                JsonArray regionsArray = config.getAsJsonArray("regions");
                for (int i = 0; i < regionsArray.size(); i++) {
                    JsonObject regionObj = regionsArray.get(i).getAsJsonObject();

                    String name = regionObj.has("name") ? regionObj.get("name").getAsString() : "Farm " + (i + 1);
                    boolean useRadius = regionObj.has("useRadius") && regionObj.get("useRadius").getAsBoolean();

                    FarmRegion region;
                    if (useRadius) {
                        int radius = regionObj.has("radius") ? regionObj.get("radius").getAsInt() : 10;
                        region = new FarmRegion(name, radius);
                    } else {
                        region = new FarmRegion(name);

                        if (regionObj.has("pos1")) {
                            JsonObject pos1 = regionObj.getAsJsonObject("pos1");
                            int x = pos1.get("x").getAsInt();
                            int y = pos1.get("y").getAsInt();
                            int z = pos1.get("z").getAsInt();
                            region.setPos1(new BlockPos(x, y, z));
                        }

                        if (regionObj.has("pos2")) {
                            JsonObject pos2 = regionObj.getAsJsonObject("pos2");
                            int x = pos2.get("x").getAsInt();
                            int y = pos2.get("y").getAsInt();
                            int z = pos2.get("z").getAsInt();
                            region.setPos2(new BlockPos(x, y, z));
                        }
                    }

                    regionManager.addRegion(region);
                }
            }

            System.out.println("[AutoNetherWart] Configuration loaded from " + CONFIG_FILE);

        } catch (IOException e) {
            System.err.println("[AutoNetherWart] Failed to load configuration: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("[AutoNetherWart] Error parsing configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Создает конфигурацию по умолчанию
     */
    public void createDefault() {
        // Настройки уже установлены по умолчанию в модуле
        // Создаем пример региона
        FarmRegion defaultRegion = new FarmRegion("Farm 1");
        module.getRegionManager().addRegion(defaultRegion);

        // Сохраняем
        save();
    }

    /**
     * Сбрасывает конфигурацию к значениям по умолчанию
     */
    public void reset() {
        module.getRegionManager().clear();
        createDefault();
    }
}
