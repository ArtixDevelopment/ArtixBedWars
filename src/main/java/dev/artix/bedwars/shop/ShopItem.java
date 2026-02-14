package dev.artix.bedwars.shop;

import dev.artix.bedwars.generator.GeneratorType;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class ShopItem {
    private final String id;
    private final ItemStack item;
    private final GeneratorType currency;
    private final int price;
    private final ShopCategory category;

    public ShopItem(String id, ItemStack item, GeneratorType currency, int price, ShopCategory category) {
        this.id = id;
        this.item = item;
        this.currency = currency;
        this.price = price;
        this.category = category;
    }

    public String getId() { return id; }
    public ItemStack getItem() { return item; }
    public GeneratorType getCurrency() { return currency; }
    public int getPrice() { return price; }
    public ShopCategory getCategory() { return category; }
}
