package net.autotrost.region;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Менеджер регионов для управления множественными зонами фарма
 */
public class RegionManager {
    private final List<FarmRegion> regions;
    private FarmRegion activeRegion;

    public RegionManager() {
        this.regions = new ArrayList<>();
        this.activeRegion = null;
    }

    /**
     * Добавляет новый регион
     */
    public void addRegion(FarmRegion region) {
        if (!regions.contains(region)) {
            regions.add(region);
            if (activeRegion == null) {
                activeRegion = region;
            }
        }
    }

    /**
     * Удаляет регион
     */
    public void removeRegion(FarmRegion region) {
        regions.remove(region);
        if (activeRegion == region) {
            activeRegion = regions.isEmpty() ? null : regions.get(0);
        }
    }

    /**
     * Удаляет регион по имени
     */
    public void removeRegion(String name) {
        regions.removeIf(r -> r.getName().equals(name));
    }

    /**
     * Получает регион по имени
     */
    public Optional<FarmRegion> getRegion(String name) {
        return regions.stream()
            .filter(r -> r.getName().equals(name))
            .findFirst();
    }

    /**
     * Устанавливает активный регион
     */
    public void setActiveRegion(FarmRegion region) {
        if (regions.contains(region)) {
            this.activeRegion = region;
        }
    }

    /**
     * Устанавливает активный регион по имени
     */
    public void setActiveRegion(String name) {
        getRegion(name).ifPresent(region -> this.activeRegion = region);
    }

    /**
     * Получает активный регион
     */
    public FarmRegion getActiveRegion() {
        return activeRegion;
    }

    /**
     * Получает все регионы
     */
    public List<FarmRegion> getAllRegions() {
        return new ArrayList<>(regions);
    }

    /**
     * Очищает все регионы
     */
    public void clear() {
        regions.clear();
        activeRegion = null;
    }

    /**
     * Получает количество регионов
     */
    public int getRegionCount() {
        return regions.size();
    }

    /**
     * Проверяет, есть ли активный регион
     */
    public boolean hasActiveRegion() {
        return activeRegion != null && activeRegion.isValid();
    }
}
