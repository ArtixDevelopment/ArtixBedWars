package dev.artix.bedwars.arena;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.team.TeamColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class ArenaManager {
    private final BedWars plugin;
    private final Map<String, Arena> arenas = new HashMap<>();
    private final File arenaFolder;

    public ArenaManager(BedWars plugin) {
        this.plugin = plugin;
        this.arenaFolder = new File(plugin.getDataFolder(), "arenas");
        if (!arenaFolder.exists()) arenaFolder.mkdirs();
        loadArenas();
    }

    public void loadArenas() {
        arenas.clear();
        File[] files = arenaFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        for (File f : files) {
            Arena a = loadArena(f);
            if (a != null) arenas.put(a.getId(), a);
        }
    }

    private Arena loadArena(File file) {
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        String id = cfg.getString("id", file.getName().replace(".yml", ""));
        Arena a = new Arena(id);
        a.setDisplayName(cfg.getString("displayName", id));
        String worldName = cfg.getString("world", "world");
        a.setWorldName(worldName);
        World world = Bukkit.getWorld(worldName);
        if (world != null && cfg.contains("lobby")) {
            a.setLobbySpawn(new Location(world,
                    cfg.getDouble("lobby.x"), cfg.getDouble("lobby.y"), cfg.getDouble("lobby.z"),
                    (float) cfg.getDouble("lobby.yaw"), (float) cfg.getDouble("lobby.pitch")));
        }
        for (TeamColor color : TeamColor.values()) {
            String key = "teams." + color.name();
            if (!cfg.contains(key)) continue;
            Team t = new Team(color);
            if (world != null && cfg.contains(key + ".spawn")) {
                t.setSpawn(new Location(world,
                        cfg.getDouble(key + ".spawn.x"), cfg.getDouble(key + ".spawn.y"), cfg.getDouble(key + ".spawn.z"),
                        (float) cfg.getDouble(key + ".spawn.yaw"), (float) cfg.getDouble(key + ".spawn.pitch")));
            }
            if (cfg.contains(key + ".bed.head")) {
                World w = world;
                if (w == null) w = Bukkit.getWorld(cfg.getString(key + ".bed.head.world", worldName));
                if (w != null) {
                    t.setBedHead(new Location(w, cfg.getInt(key + ".bed.head.x"), cfg.getInt(key + ".bed.head.y"), cfg.getInt(key + ".bed.head.z")));
                }
            }
            if (cfg.contains(key + ".bed.foot")) {
                World w = world;
                if (w == null) w = Bukkit.getWorld(cfg.getString(key + ".bed.foot.world", worldName));
                if (w != null) {
                    t.setBedFoot(new Location(w, cfg.getInt(key + ".bed.foot.x"), cfg.getInt(key + ".bed.foot.y"), cfg.getInt(key + ".bed.foot.z")));
                }
            }
            a.addTeam(color, t);
        }
        a.setConfigured(true);
        return a;
    }

    public Arena getArena(String id) { return arenas.get(id); }
    public Collection<Arena> getArenas() { return arenas.values(); }
    public Set<String> getArenaIds() { return arenas.keySet(); }

    public void createArena(String id) {
        Arena a = new Arena(id);
        arenas.put(id, a);
        a.save(new File(arenaFolder, id + ".yml"));
    }

    public void saveArena(Arena a) {
        a.save(new File(arenaFolder, a.getId() + ".yml"));
    }
}
