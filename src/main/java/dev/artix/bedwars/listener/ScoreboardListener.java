package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameState;
import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.util.ScoreboardUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class ScoreboardListener implements Listener {
    private final BedWars plugin;

    public ScoreboardListener(BedWars plugin) {
        this.plugin = plugin;
        if (plugin.getConfig().getBoolean("scoreboard.enabled", true)) {
            startScoreboardUpdate();
        }
    }

    private void startScoreboardUpdate() {
        int interval = plugin.getConfig().getInt("scoreboard.update-interval-ticks", 20);
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : plugin.getServer().getOnlinePlayers()) {
                    Game game = plugin.getGameManager().getGameByPlayer(p.getUniqueId());
                    if (game != null) {
                        ScoreboardUtil.update(p, game, plugin);
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, interval);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        Game game = plugin.getGameManager().getGameByPlayer(e.getPlayer().getUniqueId());
        if (game != null) {
            ScoreboardUtil.update(e.getPlayer(), game, plugin);
        }
    }
}
