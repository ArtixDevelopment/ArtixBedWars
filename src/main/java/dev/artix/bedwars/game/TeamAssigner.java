package dev.artix.bedwars.game;

import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.team.TeamColor;
import org.bukkit.entity.Player;

import java.util.Comparator;
import java.util.Optional;

public final class TeamAssigner {

    public static void assign(Player player, Game game) {
        Team current = game.getTeamByPlayer(player.getUniqueId());
        if (current != null) current.removePlayer(player.getUniqueId());
        Optional<Team> smallest = game.getArena().getTeams().values().stream()
                .filter(t -> t.getSize() < 4)
                .min(Comparator.comparingInt(Team::getSize));
        if (smallest.isPresent()) {
            smallest.get().addPlayer(player.getUniqueId());
        }
    }
}
