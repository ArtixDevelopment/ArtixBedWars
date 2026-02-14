package dev.artix.bedwars.shop;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameState;
import dev.artix.bedwars.generator.GeneratorType;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShopListener implements Listener {
    private final BedWars plugin;
    private final Map<UUID, ShopCategory> openCategory = new HashMap<>();

    public ShopListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onVillagerClick(PlayerInteractEntityEvent e) {
        if (!(e.getRightClicked() instanceof Villager)) return;
        Player p = e.getPlayer();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p.getUniqueId());
        if (game == null || game.getState() != GameState.PLAYING) return;
        e.setCancelled(true);
        openMainMenu(p, game);
    }

    private void openMainMenu(Player p, Game game) {
        Inventory inv = plugin.getServer().createInventory(null, 54, MessageUtil.color("&8Loja"));
        int i = 0;
        for (ShopCategory cat : ShopCategory.values()) {
            ItemStack icon = cat.getIcon();
            ItemMeta meta = icon.hasItemMeta() ? icon.getItemMeta() : plugin.getServer().getItemFactory().getItemMeta(icon.getType());
            if (meta != null) {
                meta.setDisplayName(MessageUtil.color("&a" + cat.getDisplayName()));
                icon.setItemMeta(meta);
            }
            inv.setItem(i++, icon);
        }
        p.openInventory(inv);
        openCategory.put(p.getUniqueId(), null);
    }

    public void openCategory(Player p, ShopCategory cat) {
        Game game = plugin.getGameManager().getGameByPlayer(p.getUniqueId());
        if (game == null) return;
        Inventory inv = plugin.getServer().createInventory(null, 54, MessageUtil.color("&8" + cat.getDisplayName()));
        int i = 0;
        for (ShopItem item : plugin.getShopManager().getItems(cat)) {
            ItemStack display = item.getItem().clone();
            ItemMeta meta = display.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(MessageUtil.color("&e" + formatName(display) + " &7- &f" + item.getPrice() + " " + item.getCurrency().getDisplayName()));
                display.setItemMeta(meta);
            }
            inv.setItem(i++, display);
        }
        p.openInventory(inv);
        openCategory.put(p.getUniqueId(), cat);
    }

    private String formatName(ItemStack i) {
        String n = i.getType().name().toLowerCase().replace("_", " ");
        if (i.getAmount() > 1) n = n + " x" + i.getAmount();
        return n;
    }

    public ShopCategory getOpenCategory(UUID uuid) {
        return openCategory.get(uuid);
    }

    public void setOpenCategory(UUID uuid, ShopCategory cat) {
        openCategory.put(uuid, cat);
    }

    public void close(UUID uuid) {
        openCategory.remove(uuid);
    }

    public boolean tryPurchase(Player p, ShopItem item) {
        int have = countCurrency(p, item.getCurrency());
        if (have < item.getPrice()) {
            MessageUtil.send(p, plugin.getMessages().getString("shop-cannot-afford"));
            return false;
        }
        removeCurrency(p, item.getCurrency(), item.getPrice());
        p.getInventory().addItem(item.getItem().clone());
        MessageUtil.send(p, plugin.getMessages().getString("shop-purchase"));
        return true;
    }

    private int countCurrency(Player p, GeneratorType type) {
        Material m = type.getMaterial();
        int c = 0;
        for (ItemStack i : p.getInventory().getContents()) {
            if (i != null && i.getType() == m) c += i.getAmount();
        }
        return c;
    }

    private void removeCurrency(Player p, GeneratorType type, int amount) {
        Material m = type.getMaterial();
        int left = amount;
        for (int i = 0; i < p.getInventory().getSize() && left > 0; i++) {
            ItemStack stack = p.getInventory().getItem(i);
            if (stack != null && stack.getType() == m) {
                int take = Math.min(stack.getAmount(), left);
                stack.setAmount(stack.getAmount() - take);
                left -= take;
            }
        }
    }
}
