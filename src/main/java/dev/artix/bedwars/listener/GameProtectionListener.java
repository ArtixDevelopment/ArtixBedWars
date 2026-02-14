package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GameProtectionListener implements Listener {
    private final BedWars plugin;

    public GameProtectionListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        if (plugin.getGameManager().isInGame(e.getPlayer().getUniqueId())) {
            plugin.getGameManager().leave(e.getPlayer());
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player)) return;
        Game game = plugin.getGameManager().getGameByPlayer(e.getEntity().getUniqueId());
        if (game == null) return;
        if (game.getState() == GameState.WAITING || game.getState() == GameState.STARTING) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamageByEntity(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player) || !(e.getDamager() instanceof Player)) return;
        Game game = plugin.getGameManager().getGameByPlayer(e.getEntity().getUniqueId());
        if (game == null) return;
        if (game.getState() != GameState.PLAYING) e.setCancelled(true);
        Game gameAttacker = plugin.getGameManager().getGameByPlayer(e.getDamager().getUniqueId());
        if (game != gameAttacker) return;
        if (game.getTeamByPlayer(e.getEntity().getUniqueId()) != null
                && game.getTeamByPlayer(e.getEntity().getUniqueId()).equals(game.getTeamByPlayer(e.getDamager().getUniqueId()))) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        Game game = plugin.getGameManager().getGameByPlayer(e.getPlayer().getUniqueId());
        if (game != null && (game.getState() == GameState.WAITING || game.getState() == GameState.STARTING)) {
            e.setCancelled(true);
        }
    }
}
