package com.hoeharvest;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

/**
 * 管理作物收割与杂草清除的核心逻辑
 */
public class CropManager {

    private final HoeHarvest plugin;

    // 所有可收割的作物（成熟时 age 属性达到最大值）
    private static final Set<Material> CROPS = new HashSet<>(Arrays.asList(
            Material.WHEAT,
            Material.CARROTS,
            Material.POTATOES,
            Material.BEETROOTS,
            Material.NETHER_WART,
            Material.COCOA,
            Material.PITCHER_CROP,
            Material.TORCHFLOWER_CROP
    ));

    // 所有可清除的杂草/花草
    private static final Set<Material> WEEDS = new HashSet<>(Arrays.asList(
            // 高草/蕨类
            Material.SHORT_GRASS,
            Material.TALL_GRASS,
            Material.FERN,
            Material.LARGE_FERN,
            // 小型花
            Material.DANDELION,
            Material.POPPY,
            Material.BLUE_ORCHID,
            Material.ALLIUM,
            Material.AZURE_BLUET,
            Material.RED_TULIP,
            Material.ORANGE_TULIP,
            Material.WHITE_TULIP,
            Material.PINK_TULIP,
            Material.OXEYE_DAISY,
            Material.CORNFLOWER,
            Material.LILY_OF_THE_VALLEY,
            Material.WITHER_ROSE,
            Material.TORCHFLOWER,
            // 大型花（双格高）
            Material.SUNFLOWER,
            Material.LILAC,
            Material.ROSE_BUSH,
            Material.PEONY,
            Material.PITCHER_PLANT,
            // 藤蔓/其他
            Material.VINE,
            Material.TWISTING_VINES,
            Material.TWISTING_VINES_PLANT,
            Material.WEEPING_VINES,
            Material.WEEPING_VINES_PLANT,
            Material.LILY_PAD,
            Material.SWEET_BERRY_BUSH,
            Material.DEAD_BUSH
    ));

    // 双格高植物的上半部分（需要额外清除）
    private static final Set<Material> DOUBLE_TALL_UPPER = new HashSet<>(Arrays.asList(
            Material.SUNFLOWER, Material.LILAC, Material.ROSE_BUSH,
            Material.PEONY, Material.TALL_GRASS, Material.LARGE_FERN,
            Material.PITCHER_PLANT
    ));

    public CropManager(HoeHarvest plugin) {
        this.plugin = plugin;
    }

    /**
     * 判断方块是否为可收割的成熟作物
     */
    public boolean isMatureCrop(Block block) {
        if (!CROPS.contains(block.getType())) return false;
        BlockData data = block.getBlockData();
        if (data instanceof Ageable) {
            Ageable ageable = (Ageable) data;
            return ageable.getAge() >= ageable.getMaximumAge();
        }
        // 下界疣和可可豆也是 Ageable
        return false;
    }

    /**
     * 判断方块是否为可清除的杂草/花草
     */
    public boolean isWeed(Block block) {
        return WEEDS.contains(block.getType());
    }

    /**
     * 收割指定位置的成熟作物
     * 掉落物正常给，但作物重置为 age=0
     */
    public void harvestCrop(Block block, Player player) {
        if (!isMatureCrop(block)) return;

        World world = block.getWorld();
        Location loc = block.getLocation().add(0.5, 0.5, 0.5);

        // 获取作物原本的掉落物（模拟破坏掉落）
        Collection<ItemStack> drops = block.getDrops(player.getInventory().getItemInMainHand());
        for (ItemStack drop : drops) {
            world.dropItemNaturally(loc, drop);
        }

        // 重置作物为幼苗状态
        BlockData data = block.getBlockData();
        if (data instanceof Ageable) {
            Ageable ageable = (Ageable) data;
            ageable.setAge(0);
            block.setBlockData(ageable, false);
        }

        // 播放音效
        if (plugin.getHarvestConfig().isSoundEnabled()) {
            world.playSound(loc, Sound.BLOCK_CROP_BREAK, 0.5f, 1.0f);
        }
    }

    /**
     * 清除指定位置的杂草/花草
     */
    public void clearWeed(Block block, Player player) {
        if (!isWeed(block)) return;

        World world = block.getWorld();
        Location loc = block.getLocation().add(0.5, 0.5, 0.5);

        // 如果是双格高植物的上半部分，先处理下半部分
        if (DOUBLE_TALL_UPPER.contains(block.getType())) {
            Block below = block.getRelative(0, -1, 0);
            if (below.getType() == block.getType()) {
                // 清除下半部分（自然掉落）
                below.breakNaturally(player.getInventory().getItemInMainHand());
            }
        }

        // 清除当前方块
        block.breakNaturally(player.getInventory().getItemInMainHand());

        // 播放音效
        if (plugin.getHarvestConfig().isSoundEnabled()) {
            world.playSound(loc, Sound.BLOCK_GRASS_BREAK, 0.5f, 1.0f);
        }
    }

    /**
     * 获取以目标方块为中心的收割范围方块列表
     */
    public List<Block> getAreaBlocks(Block center) {
        int radius = plugin.getHarvestConfig().getRadius();
        List<Block> blocks = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                blocks.add(center.getRelative(x, 0, z));
            }
        }
        return blocks;
    }
}
