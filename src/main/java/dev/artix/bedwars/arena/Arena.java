package dev.artix.bedwars.arena;

import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.team.TeamColor;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class Arena {
    private final String id;
    private String displayName;
    private String worldName;
    private Location lobbySpawn;
    private final Map<TeamColor, Team> teams = new HashMap<>();
    private boolean configured;

    public Arena(String id) {
        this.id = id;
        this.displayName = id;
        this.configured = false;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getWorldName() { return worldName; }
    public void setWorldName(String worldName) { this.worldName = worldName; }
    public Location getLobbySpawn() { return lobbySpawn; }
    public void setLobbySpawn(Location lobbySpawn) { this.lobbySpawn = lobbySpawn; }
    public Map<TeamColor, Team> getTeams() { return teams; }
    public Team getTeam(TeamColor color) { return teams.get(color); }
    public boolean isConfigured() { return configured; }
    public void setConfigured(boolean configured) { this.configured = configured; }

    public void addTeam(TeamColor color, Team team) {
        teams.put(color, team);
    }

    public void resetTeams() {
        for (Team t : teams.values()) {
            t.getPlayers().clear();
            t.setBedDestroyed(false);
            t.setSharpnessLevel(0);
            t.setProtectionLevel(0);
            t.setHasteLevel(0);
            t.setForgeLevel(0);
            t.setHealPool(false);
            t.setTrapsActivated(0);
        }
    }

    public void save(File file) {
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        cfg.set("id", id);
        cfg.set("displayName", displayName);
        cfg.set("world", worldName);
        if (lobbySpawn != null) {
            cfg.set("lobby.world", lobbySpawn.getWorld().getName());
            cfg.set("lobby.x", lobbySpawn.getX());
            cfg.set("lobby.y", lobbySpawn.getY());
            cfg.set("lobby.z", lobbySpawn.getZ());
            cfg.set("lobby.yaw", (double) lobbySpawn.getYaw());
            cfg.set("lobby.pitch", (double) lobbySpawn.getPitch());
        }
        for (Map.Entry<TeamColor, Team> e : teams.entrySet()) {
            String key = "teams." + e.getKey().name();
            Team t = e.getValue();
            if (t.getSpawn() != null) {
                cfg.set(key + ".spawn.world", t.getSpawn().getWorld().getName());
                cfg.set(key + ".spawn.x", t.getSpawn().getX());
                cfg.set(key + ".spawn.y", t.getSpawn().getY());
                cfg.set(key + ".spawn.z", t.getSpawn().getZ());
                cfg.set(key + ".spawn.yaw", (double) t.getSpawn().getYaw());
                cfg.set(key + ".spawn.pitch", (double) t.getSpawn().getPitch());
            }
            if (t.getBedHead() != null) {
                cfg.set(key + ".bed.head.world", t.getBedHead().getWorld().getName());
                cfg.set(key + ".bed.head.x", t.getBedHead().getBlockX());
                cfg.set(key + ".bed.head.y", t.getBedHead().getBlockY());
                cfg.set(key + ".bed.head.z", t.getBedHead().getBlockZ());
            }
            if (t.getBedFoot() != null) {
                cfg.set(key + ".bed.foot.world", t.getBedFoot().getWorld().getName());
                cfg.set(key + ".bed.foot.x", t.getBedFoot().getBlockX());
                cfg.set(key + ".bed.foot.y", t.getBedFoot().getBlockY());
                cfg.set(key + ".bed.foot.z", t.getBedFoot().getBlockZ());
            }
        }
        try { cfg.save(file); } catch (Exception ignored) {}
    }

    public static Arena load(File file) {
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        String id = cfg.getString("id", file.getName().replace(".yml", ""));
        Arena a = new Arena(id);
        a.setDisplayName(cfg.getString("displayName", id));
        a.setWorldName(cfg.getString("world", "world"));
        // lobby load in ArenaManager with world
        for (TeamColor color : TeamColor.values()) {
            if (!cfg.contains("teams." + color.name())) continue;
            Team t = new Team(color);
            String key = "teams." + color.name();
            if (cfg.contains(key + ".spawn")) {
                // spawn loaded in ArenaManager with world
            }
            if (cfg.contains(key + ".bed.head")) {
                // bed loaded in ArenaManager
            }
            a.addTeam(color, t);
        }
        a.setConfigured(true);
        return a;
    }
}
