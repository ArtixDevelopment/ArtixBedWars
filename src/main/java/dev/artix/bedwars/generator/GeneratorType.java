package dev.artix.bedwars.generator;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public enum GeneratorType {
    IRON(Material.IRON_INGOT, 1, "Ferro"),
    GOLD(Material.GOLD_INGOT, 1, "Ouro"),
    EMERALD(Material.EMERALD, 1, "Esmeralda"),
    DIAMOND(Material.DIAMOND, 1, "Diamante");

    private final Material material;
    private final int amount;
    private final String displayName;

    GeneratorType(Material material, int amount, String displayName) {
        this.material = material;
        this.amount = amount;
        this.displayName = displayName;
    }

    public Material getMaterial() { return material; }
    public int getAmount() { return amount; }
    public String getDisplayName() { return displayName; }

    public ItemStack toItemStack() {
        return new ItemStack(material, amount);
    }
}
