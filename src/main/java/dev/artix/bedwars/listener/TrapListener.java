package dev.artix.bedwars.listener;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameState;
import dev.artix.bedwars.team.Team;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class TrapListener implements Listener {
    private static final int BED_RADIUS = 5;

    private final BedWars plugin;

    public TrapListener(BedWars plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getFrom().getBlockX() == e.getTo().getBlockX()
                && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) return;
        Player p = e.getPlayer();
        GameManager gm = plugin.getGameManager();
        Game game = gm.getGameByPlayer(p.getUniqueId());
        if (game == null || game.getState() != GameState.PLAYING) return;
        Team myTeam = game.getTeamByPlayer(p.getUniqueId());
        if (myTeam == null) return;
        Location loc = p.getLocation();
        for (Team other : game.getArena().getTeams().values()) {
            if (other.getColor() == myTeam.getColor()) continue;
            if (other.getTrapsActivated() > 0) continue;
            if (other.isBedDestroyed()) continue;
            Location bed = other.getBedHead() != null ? other.getBedHead() : other.getBedFoot();
            if (bed == null || !bed.getWorld().equals(loc.getWorld())) continue;
            if (bed.distanceSquared(loc) <= BED_RADIUS * BED_RADIUS) {
                other.setTrapsActivated(1);
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, 200, 0), true);
            }
        }
    }
}
