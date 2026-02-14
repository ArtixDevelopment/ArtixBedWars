package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameState;
import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

public class BedBreakListener implements Listener {
    private final BedWars plugin;

    public BedBreakListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        Block block = e.getBlock();
        if (block.getType() != Material.BED) return;
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(e.getPlayer().getUniqueId());
        if (game == null || game.getState() != GameState.PLAYING) return;
        Team targetTeam = null;
        for (Team t : game.getArena().getTeams().values()) {
            if (t.isBedLocation(block.getLocation())) {
                targetTeam = t;
                break;
            }
        }
        if (targetTeam == null) return;
        Team playerTeam = game.getTeamByPlayer(e.getPlayer().getUniqueId());
        if (playerTeam != null && playerTeam.getColor() == targetTeam.getColor()) {
            e.setCancelled(true);
            MessageUtil.send(e.getPlayer(), "&cVocê não pode quebrar a cama do seu próprio time!");
            return;
        }
        targetTeam.setBedDestroyed(true);
        if (plugin.getPassManager() != null) {
            plugin.getPassManager().addMissionProgress(e.getPlayer().getUniqueId(), "daily", "break_bed", 1);
        }
        String msg = plugin.getMessages().getString("game-bed-destroyed-by", "game-bed-destroyed-by")
                .replace("%team%", targetTeam.getColor().getColoredName())
                .replace("%player%", e.getPlayer().getDisplayName());
        MessageUtil.broadcast(game, msg);
        plugin.getGameRunner().checkWin(game);
    }
}
