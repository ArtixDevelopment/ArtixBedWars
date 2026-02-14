package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.shop.ShopCategory;
import dev.artix.bedwars.shop.ShopItem;
import dev.artix.bedwars.shop.ShopListener;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

public class ShopInventoryListener implements Listener {
    private final BedWars plugin;

    public ShopInventoryListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) return;
        Player p = (Player) e.getWhoClicked();
        Inventory inv = e.getInventory();
        String title = inv.getTitle();
        if (!title.startsWith("\u00a78")) return;
        e.setCancelled(true);
        ShopListener sl = plugin.getShopListener();
        if (title.equals("\u00a78Loja")) {
            int slot = e.getRawSlot();
            if (slot < 0 || slot >= ShopCategory.values().length) return;
            ShopCategory[] cats = ShopCategory.values();
            if (slot < cats.length) {
                p.closeInventory();
                sl.openCategory(p, cats[slot]);
            }
            return;
        }
        ShopCategory open = sl.getOpenCategory(p.getUniqueId());
        if (open == null) return;
        int slot = e.getRawSlot();
        ShopItem item = plugin.getShopManager().getItem(open, slot);
        if (item != null) {
            sl.tryPurchase(p, item);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getPlayer() instanceof Player) {
            plugin.getShopListener().close(e.getPlayer().getUniqueId());
        }
    }
}
