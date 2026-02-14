package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameState;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public class GameBlockListener implements Listener {
    private final BedWars plugin;

    public GameBlockListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Game game = plugin.getGameManager().getGameByPlayer(e.getPlayer().getUniqueId());
        if (game == null || game.getState() != GameState.PLAYING) return;
        // Bed handling is in BedBreakListener
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e) {
        Game game = plugin.getGameManager().getGameByPlayer(e.getPlayer().getUniqueId());
        if (game == null || game.getState() != GameState.PLAYING) return;
        // Allow placing blocks in game
    }
}
