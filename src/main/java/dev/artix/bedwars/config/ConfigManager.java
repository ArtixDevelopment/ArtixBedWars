package dev.artix.bedwars.config;

import dev.artix.bedwars.BedWars;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class ConfigManager {
    private final BedWars plugin;
    private FileConfiguration messages;

    public ConfigManager(BedWars plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        loadMessages();
    }

    public void loadMessages() {
        File f = new File(plugin.getDataFolder(), "messages.yml");
        if (!f.exists()) plugin.saveResource("messages.yml", false);
        messages = YamlConfiguration.loadConfiguration(f);
    }

    public FileConfiguration getMessages() {
        return messages;
    }
}
