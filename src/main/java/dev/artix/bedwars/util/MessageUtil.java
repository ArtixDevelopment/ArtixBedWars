package dev.artix.bedwars.util;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class MessageUtil {

    public static String color(String s) {
        if (s == null) return "";
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static void send(Player p, String message) {
        if (p != null && p.isOnline() && message != null) {
            p.sendMessage(color(BedWars.getInstance().getMessages().getString("prefix", "&8[&cBedWars&8] ") + message));
        }
    }

    public static void broadcast(Game game, String message) {
        String full = color(BedWars.getInstance().getMessages().getString("prefix", "&8[&cBedWars&8] ") + message);
        for (UUID u : game.getPlayers()) {
            Player p = org.bukkit.Bukkit.getPlayer(u);
            if (p != null && p.isOnline()) p.sendMessage(full);
        }
    }
}
