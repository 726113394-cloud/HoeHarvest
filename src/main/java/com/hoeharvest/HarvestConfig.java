package com.hoeharvest;

import org.bukkit.configuration.file.FileConfiguration;

public class HarvestConfig {

    private final int radius;
    private final int durabilityCost;
    private final boolean soundEnabled;

    public HarvestConfig(HoeHarvest plugin) {
        FileConfiguration cfg = plugin.getConfig();
        this.radius = cfg.getInt("harvest-radius", 1);       // 1 = 3x3
        this.durabilityCost = cfg.getInt("durability-cost", 3);
        this.soundEnabled = cfg.getBoolean("sound-enabled", true);
    }

    /**
     * 获取收割半径（以作物为中心，向四周延伸的格数）
     * 1 = 3x3, 2 = 5x5, 3 = 7x7
     */
    public int getRadius() {
        return radius;
    }

    public int getDurabilityCost() {
        return durabilityCost;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }
}
