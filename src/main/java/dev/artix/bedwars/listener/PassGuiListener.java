package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

public class PassGuiListener implements Listener {
    private final BedWars plugin;

    public PassGuiListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        String title = e.getView().getTitle();
        String passTitle = MessageUtil.color(plugin.getMessages().getString("pass-title", "&bPasse de Batalha"));
        if (title.equals(passTitle)) {
            e.setCancelled(true);
        }
    }
}
