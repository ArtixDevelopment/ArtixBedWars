package dev.artix.bedwars.shop;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum ShopCategory {
    BLOCKS("Blocos", Material.WOOL, (byte) 0),
    ARMOR("Armaduras", Material.LEATHER_CHESTPLATE, (byte) 0),
    TOOLS("Ferramentas", Material.IRON_PICKAXE, (byte) 0),
    WEAPONS("Armas", Material.GOLD_SWORD, (byte) 0),
    POTIONS("Poções", Material.POTION, (byte) 0),
    UTILITY("Utilidades", Material.TNT, (byte) 0);

    private final String displayName;
    private final Material icon;
    private final byte data;

    ShopCategory(String displayName, Material icon, byte data) {
        this.displayName = displayName;
        this.icon = icon;
        this.data = data;
    }

    public String getDisplayName() { return displayName; }
    public ItemStack getIcon() {
        ItemStack i = new ItemStack(icon, 1, data);
        return i;
    }
}
