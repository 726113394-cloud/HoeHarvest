package com.hoeharvest;

import org.bukkit.plugin.java.JavaPlugin;

public class HoeHarvest extends JavaPlugin {

    private static HoeHarvest instance;
    private HarvestConfig config;

    @Override
    public void onEnable() {
        instance = this;

        // 保存默认配置
        saveDefaultConfig();
        config = new HarvestConfig(this);

        // 注册事件监听
        getServer().getPluginManager().registerEvents(new HarvestListener(this), this);

        getLogger().info("锄头也是镰刀 v" + getDescription().getVersion() + " 已启用");
    }

    @Override
    public void onDisable() {
        getLogger().info("锄头也是镰刀 已禁用");
    }

    public static HoeHarvest getInstance() {
        return instance;
    }

    public HarvestConfig getHarvestConfig() {
        return config;
    }
}
