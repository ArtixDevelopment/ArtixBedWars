package dev.artix.bedwars.pass;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PassManager {

    private final BedWars plugin;
    private final Map<UUID, PassProfile> profiles = new HashMap<>();
    private File file;
    private FileConfiguration config;

    public PassManager(BedWars plugin) {
        this.plugin = plugin;
        load();
    }

    private void load() {
        file = new File(plugin.getDataFolder(), "pass.yml");
        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        config = YamlConfiguration.loadConfiguration(file);

        if (!config.isInt("season.id")) {
            config.set("season.id", 1);
        }
        if (!config.isSet("season.name")) {
            config.set("season.name", "Temporada 1");
        }
        if (!config.isSet("season.enabled")) {
            config.set("season.enabled", true);
        }

        if (config.isConfigurationSection("players")) {
            for (String key : config.getConfigurationSection("players").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    int level = config.getInt("players." + key + ".level", 1);
                    int xp = config.getInt("players." + key + ".xp", 0);
                    int seasonId = config.getInt("players." + key + ".season", config.getInt("season.id", 1));
                    profiles.put(uuid, new PassProfile(uuid, level, xp, seasonId));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        save(); // garante defaults gravados
    }

    public void save() {
        if (config == null) return;
        for (Map.Entry<UUID, PassProfile> e : profiles.entrySet()) {
            String key = e.getKey().toString();
            PassProfile p = e.getValue();
            config.set("players." + key + ".level", p.getLevel());
            config.set("players." + key + ".xp", p.getXp());
            config.set("players." + key + ".season", p.getSeasonId());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private int getCurrentSeasonId() {
        return config.getInt("season.id", 1);
    }

    public String getSeasonName() {
        return config.getString("season.name", "Temporada 1");
    }

    public void setSeason(int id, String name) {
        config.set("season.id", id);
        config.set("season.name", name != null && !name.isEmpty() ? name : ("Temporada " + id));
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public PassProfile getProfile(UUID uuid) {
        PassProfile p = profiles.get(uuid);
        int currentSeason = getCurrentSeasonId();
        if (p == null) {
            p = new PassProfile(uuid, 1, 0, currentSeason);
            profiles.put(uuid, p);
        } else if (p.getSeasonId() != currentSeason) {
            // nova temporada: resetar apenas o passe
            p.setLevel(1);
            p.setXp(0);
            p.setSeasonId(currentSeason);
        }
        return p;
    }

    public int getMaxLevel() {
        return Math.max(1, plugin.getConfig().getInt("pass.max-level", 50));
    }

    public int getRequiredXp(int level) {
        if (level >= getMaxLevel()) return Integer.MAX_VALUE;
        int base = plugin.getConfig().getInt("pass.xp-per-level-base", 200);
        int mult = plugin.getConfig().getInt("pass.xp-per-level-multiplier", 50);
        return base + Math.max(0, level - 1) * mult;
    }

    public void addXp(UUID uuid, int amount) {
        if (amount <= 0) return;

        if (!config.getBoolean("season.enabled", true)) return;

        PassProfile profile = getProfile(uuid);
        int maxLevel = getMaxLevel();
        if (profile.getLevel() >= maxLevel) return;

        int xp = profile.getXp() + amount;
        int level = profile.getLevel();
        boolean leveledUp = false;

        while (level < maxLevel) {
            int req = getRequiredXp(level);
            if (xp < req) break;
            xp -= req;
            level++;
            leveledUp = true;
            giveLevelRewards(uuid, level);
        }

        profile.setLevel(level);
        profile.setXp(xp);
        save();

        if (leveledUp) {
            org.bukkit.entity.Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                MessageUtil.send(player, "&bPasse &7> &aVocê subiu para o nível &e" + level + "&a!");
            }
        }
    }

    private void giveLevelRewards(UUID uuid, int level) {
        org.bukkit.OfflinePlayer off = Bukkit.getOfflinePlayer(uuid);
        String name = off.getName() != null ? off.getName() : uuid.toString();

        // trilha grátis
        if (config.isList("rewards.free." + level)) {
            List<String> cmds = config.getStringList("rewards.free." + level);
            for (String cmd : cmds) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", name));
            }
        }

        // trilha premium
        org.bukkit.entity.Player online = Bukkit.getPlayer(uuid);
        boolean hasPremium = online != null && online.hasPermission("artix.bedwars.pass.premium");
        if (hasPremium && config.isList("rewards.premium." + level)) {
            List<String> cmds = config.getStringList("rewards.premium." + level);
            for (String cmd : cmds) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("%player%", name));
            }
        }
    }

    public void addMissionProgress(UUID uuid, String type, String missionId, int amount) {
        if (!config.isConfigurationSection("missions." + type + "." + missionId)) return;
        int goal = config.getInt("missions." + type + "." + missionId + ".goal", 0);
        int xpReward = config.getInt("missions." + type + "." + missionId + ".xp", 0);
        if (goal <= 0 || xpReward <= 0) return;

        String path = "players." + uuid.toString() + ".missions." + type + "." + missionId;
        int current = config.getInt(path, 0);
        if (current < 0) return;
        current += amount;
        config.set(path, current >= goal ? -1 : current);
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (current >= goal) {
            addXp(uuid, xpReward);
            String desc = config.getString("missions." + type + "." + missionId + ".description", missionId);
            org.bukkit.entity.Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.isOnline()) {
                MessageUtil.send(player, plugin.getMessages().getString("pass-mission-complete", "&bMissão &7> &a%name% concluída! +%xp% XP")
                        .replace("%name%", desc).replace("%xp%", String.valueOf(xpReward)));
            }
        }
    }

    public int getMissionProgress(UUID uuid, String type, String missionId) {
        String path = "players." + uuid.toString() + ".missions." + type + "." + missionId;
        return Math.max(0, config.getInt(path, 0));
    }
}

