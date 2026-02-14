package dev.artix.bedwars.shop;

import dev.artix.bedwars.generator.GeneratorType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class ShopManager {
    private final Map<ShopCategory, List<ShopItem>> items = new HashMap<>();

    public ShopManager() {
        for (ShopCategory cat : ShopCategory.values()) items.put(cat, new ArrayList<>());
        registerDefaults();
    }

    private void registerDefaults() {
        add(ShopCategory.BLOCKS, "wool", new ItemStack(Material.WOOL, 16), GeneratorType.IRON, 4);
        add(ShopCategory.BLOCKS, "hardwood", new ItemStack(Material.WOOD, 16), GeneratorType.IRON, 4);
        add(ShopCategory.BLOCKS, "end_stone", new ItemStack(Material.ENDER_STONE, 12), GeneratorType.IRON, 12);
        add(ShopCategory.BLOCKS, "ladder", new ItemStack(Material.LADDER, 16), GeneratorType.IRON, 4);
        add(ShopCategory.BLOCKS, "glass", new ItemStack(Material.GLASS, 4), GeneratorType.IRON, 12);
        add(ShopCategory.BLOCKS, "obsidian", new ItemStack(Material.OBSIDIAN, 4), GeneratorType.EMERALD, 4);
        add(ShopCategory.ARMOR, "chain", new ItemStack(Material.CHAINMAIL_BOOTS), GeneratorType.IRON, 40);
        add(ShopCategory.ARMOR, "iron", new ItemStack(Material.IRON_BOOTS), GeneratorType.GOLD, 12);
        add(ShopCategory.ARMOR, "diamond", new ItemStack(Material.DIAMOND_BOOTS), GeneratorType.EMERALD, 6);
        add(ShopCategory.TOOLS, "shears", new ItemStack(Material.SHEARS), GeneratorType.IRON, 20);
        add(ShopCategory.TOOLS, "pick_wood", new ItemStack(Material.WOOD_PICKAXE), GeneratorType.IRON, 10);
        add(ShopCategory.TOOLS, "pick_iron", new ItemStack(Material.IRON_PICKAXE), GeneratorType.GOLD, 10);
        add(ShopCategory.TOOLS, "pick_diamond", new ItemStack(Material.DIAMOND_PICKAXE), GeneratorType.EMERALD, 6);
        add(ShopCategory.TOOLS, "axe_wood", new ItemStack(Material.WOOD_AXE), GeneratorType.IRON, 10);
        add(ShopCategory.TOOLS, "axe_iron", new ItemStack(Material.IRON_AXE), GeneratorType.GOLD, 10);
        add(ShopCategory.TOOLS, "axe_diamond", new ItemStack(Material.DIAMOND_AXE), GeneratorType.EMERALD, 6);
        add(ShopCategory.WEAPONS, "stick", new ItemStack(Material.STICK), GeneratorType.GOLD, 5);
        add(ShopCategory.WEAPONS, "sword_iron", new ItemStack(Material.IRON_SWORD), GeneratorType.GOLD, 10);
        add(ShopCategory.WEAPONS, "sword_diamond", new ItemStack(Material.DIAMOND_SWORD), GeneratorType.EMERALD, 4);
        add(ShopCategory.WEAPONS, "bow", new ItemStack(Material.BOW), GeneratorType.GOLD, 12);
        add(ShopCategory.WEAPONS, "arrows", new ItemStack(Material.ARROW, 8), GeneratorType.GOLD, 2);
        add(ShopCategory.UTILITY, "gapple", new ItemStack(Material.GOLDEN_APPLE), GeneratorType.GOLD, 3);
        add(ShopCategory.UTILITY, "fireball", new ItemStack(Material.FIREBALL), GeneratorType.IRON, 40);
        add(ShopCategory.UTILITY, "tnt", new ItemStack(Material.TNT), GeneratorType.GOLD, 8);
        add(ShopCategory.UTILITY, "pearl", new ItemStack(Material.ENDER_PEARL), GeneratorType.EMERALD, 4);
        add(ShopCategory.UTILITY, "water", new ItemStack(Material.WATER_BUCKET), GeneratorType.GOLD, 3);
    }

    private void add(ShopCategory cat, String id, ItemStack item, GeneratorType currency, int price) {
        items.get(cat).add(new ShopItem(id, item, currency, price, cat));
    }

    public List<ShopItem> getItems(ShopCategory category) {
        return Collections.unmodifiableList(items.get(category));
    }

    public ShopItem getItem(ShopCategory category, int slot) {
        List<ShopItem> list = items.get(category);
        if (slot < 0 || slot >= list.size()) return null;
        return list.get(slot);
    }
}
