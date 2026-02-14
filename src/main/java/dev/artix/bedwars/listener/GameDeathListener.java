package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameState;
import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class GameDeathListener implements Listener {
    private final BedWars plugin;

    public GameDeathListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        Game game = plugin.getGameManager().getGameByPlayer(p.getUniqueId());
        if (game == null || game.getState() != GameState.PLAYING) return;
        Team t = game.getTeamByPlayer(p.getUniqueId());
        if (t != null && !t.isBedDestroyed() && t.getSpawn() != null) {
            e.setRespawnLocation(t.getSpawn());
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player dead = e.getEntity();
        Game game = plugin.getGameManager().getGameByPlayer(dead.getUniqueId());
        if (game == null || game.getState() != GameState.PLAYING) return;
        e.setKeepInventory(false);
        e.getDrops().clear();
        Player killer = dead.getKiller();
        Team deadTeam = game.getTeamByPlayer(dead.getUniqueId());
        if (deadTeam != null && deadTeam.isBedDestroyed()) {
            if (killer != null) {
                game.addFinalKill(killer.getUniqueId());
            }
            MessageUtil.broadcast(game, plugin.getMessages().getString("game-eliminated").replace("%player%", dead.getDisplayName()));
            plugin.getGameRunner().checkWin(game);
        } else {
            if (killer != null) {
                game.addKill(killer.getUniqueId());
                if (plugin.getPassManager() != null) {
                    plugin.getPassManager().addMissionProgress(killer.getUniqueId(), "daily", "kills_5", 1);
                }
            }
            plugin.getGameRunner().scheduleRespawn(dead, game);
        }
    }
}
