package dev.artix.bedwars.util;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameState;
import dev.artix.bedwars.team.Team;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public final class ScoreboardUtil {

    public static void update(Player p, Game game, BedWars plugin) {
        ScoreboardManager sm = Bukkit.getScoreboardManager();
        if (sm == null) return;
        Scoreboard sb = sm.getNewScoreboard();
        Objective obj = sb.registerNewObjective("bw", "dummy");
        String title = plugin.getConfig().getString("scoreboard.title", "&e&lBEDWARS");
        obj.setDisplayName(MessageUtil.color(title));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        int line = 15;
        if (game.getState() == GameState.WAITING || game.getState() == GameState.STARTING) {
            setScore(sb, obj, " ", line--);
            setScore(sb, obj, MessageUtil.color("&fJogadores: &a" + game.getPlayerCount() + "&7/&a" + plugin.getConfig().getInt("max-players", 16)), line--);
            setScore(sb, obj, MessageUtil.color("&fEstado: &e" + (game.getState() == GameState.STARTING ? "Iniciando..." : "Aguardando")), line--);
        } else {
            setScore(sb, obj, " ", line--);
            for (Team team : game.getArena().getTeams().values()) {
                if (team.getSize() == 0) continue;
                String bed = team.isBedDestroyed() ? MessageUtil.color("&c\u2715") : MessageUtil.color("&a\u2713");
                setScore(sb, obj, team.getColor().getColoredName() + " " + bed, line--);
            }
            setScore(sb, obj, "  ", line--);
            setScore(sb, obj, MessageUtil.color("&fKills: &e" + game.getKills(p.getUniqueId())), line--);
        }
        setScore(sb, obj, MessageUtil.color("&7" + game.getArena().getDisplayName()), 0);
        p.setScoreboard(sb);
    }

    private static void setScore(Scoreboard sb, Objective obj, String text, int value) {
        org.bukkit.scoreboard.Team t = sb.getTeam("line" + value);
        if (t == null) t = sb.registerNewTeam("line" + value);
        String entry = ChatColor.values()[Math.abs(value) % ChatColor.values().length].toString();
        if (text.length() > 32) text = text.substring(0, 32);
        t.setPrefix(text);
        t.addEntry(entry);
        obj.getScore(entry).setScore(value);
    }
}
