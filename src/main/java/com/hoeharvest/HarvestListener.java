package com.hoeharvest;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Set;

public class HarvestListener implements Listener {

    private final HoeHarvest plugin;
    private final CropManager cropManager;

    // 所有锄头类型
    private static final Set<Material> HOES = Set.of(
            Material.WOODEN_HOE,
            Material.STONE_HOE,
            Material.IRON_HOE,
            Material.GOLDEN_HOE,
            Material.DIAMOND_HOE,
            Material.NETHERITE_HOE
    );

    public HarvestListener(HoeHarvest plugin) {
        this.plugin = plugin;
        this.cropManager = new CropManager(plugin);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        // 只处理右键点击方块
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        // 只处理主手（避免双发）
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        // 检查手上是不是锄头
        if (!HOES.contains(item.getType())) return;

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) return;

        // 先检查是不是杂草/花草（优先级高，因为右键草不会触发耕地）
        if (cropManager.isWeed(clickedBlock)) {
            event.setCancelled(true);

            // 范围除草
            List<Block> areaBlocks = cropManager.getAreaBlocks(clickedBlock);
            int cleared = 0;
            for (Block block : areaBlocks) {
                if (cropManager.isWeed(block)) {
                    cropManager.clearWeed(block, player);
                    cleared++;
                }
            }

            if (cleared > 0) {
                applyDurabilityCost(player);
            }
            return;
        }

        // 再检查是不是成熟作物
        if (cropManager.isMatureCrop(clickedBlock)) {
            event.setCancelled(true);

            // 获取范围内的所有方块
            List<Block> areaBlocks = cropManager.getAreaBlocks(clickedBlock);

            int harvested = 0;
            for (Block block : areaBlocks) {
                if (cropManager.isMatureCrop(block)) {
                    cropManager.harvestCrop(block, player);
                    harvested++;
                }
            }

            // 只要收割了至少一个作物就消耗耐久
            if (harvested > 0) {
                applyDurabilityCost(player);
            }

            return;
        }

        // 如果右键的是耕地（已经犁好的地），不拦截，让原版行为继续
        if (clickedBlock.getType() == Material.FARMLAND) {
            return;
        }

        // 如果右键的是其他方块（比如泥土、草方块），不拦截
        // 让原版锄头右键变耕地的行为正常触发
    }

    /**
     * 消耗锄头耐久
     */
    private void applyDurabilityCost(Player player) {
        int cost = plugin.getHarvestConfig().getDurabilityCost();
        if (cost <= 0) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) return;

        // 模拟耐久消耗
        item.damage(cost, player);
    }
}
