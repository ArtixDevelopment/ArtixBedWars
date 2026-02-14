package dev.artix.bedwars;

import dev.artix.bedwars.arena.ArenaManager;
import dev.artix.bedwars.config.ConfigManager;
import dev.artix.bedwars.game.GameManager;
import dev.artix.bedwars.game.GameRunner;
import dev.artix.bedwars.listener.*;
import dev.artix.bedwars.pass.PassManager;
import dev.artix.bedwars.room.PrivateRoomManager;
import dev.artix.bedwars.shop.ShopListener;
import dev.artix.bedwars.shop.ShopManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class BedWars extends JavaPlugin {

    private static BedWars instance;
    private ConfigManager configManager;
    private ArenaManager arenaManager;
    private GameManager gameManager;
    private GameRunner gameRunner;
    private ShopManager shopManager;
    private ShopListener shopListener;
    private PrivateRoomManager privateRoomManager;
    private PassManager passManager;

    @Override
    public void onEnable() {
        instance = this;
        configManager = new ConfigManager(this);
        arenaManager = new ArenaManager(this);
        gameManager = new GameManager(this);
        gameRunner = new GameRunner(this);
        shopManager = new ShopManager();
        shopListener = new ShopListener(this);
        privateRoomManager = new PrivateRoomManager(this);
        passManager = new PassManager(this);
        getServer().getPluginManager().registerEvents(shopListener, this);
        getServer().getPluginManager().registerEvents(new BedBreakListener(this), this);
        getServer().getPluginManager().registerEvents(new GameBlockListener(this), this);
        getServer().getPluginManager().registerEvents(new GameDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new GameProtectionListener(this), this);
        getServer().getPluginManager().registerEvents(new ShopInventoryListener(this), this);
        getServer().getPluginManager().registerEvents(new ScoreboardListener(this), this);
        getServer().getPluginManager().registerEvents(new PassGuiListener(this), this);
        getServer().getPluginManager().registerEvents(new TrapListener(this), this);
        org.bukkit.command.PluginCommand cmd = getCommand("bedwars");
        if (cmd != null) cmd.setExecutor(new dev.artix.bedwars.command.BedWarsCommand(this));
        org.bukkit.command.PluginCommand salaCmd = getCommand("sala");
        if (salaCmd != null) salaCmd.setExecutor(new dev.artix.bedwars.command.SalaCommand(this));
        org.bukkit.command.PluginCommand passCmd = getCommand("passe");
        if (passCmd != null) passCmd.setExecutor(new dev.artix.bedwars.command.PassCommand(this));
    }

    @Override
    public void onDisable() {
        for (org.bukkit.entity.Player p : getServer().getOnlinePlayers()) {
            if (gameManager.isInGame(p.getUniqueId())) {
                gameManager.leave(p);
            }
        }
        if (passManager != null) passManager.save();
    }

    public static BedWars getInstance() { return instance; }
    public FileConfiguration getMessages() { return configManager.getMessages(); }
    public ArenaManager getArenaManager() { return arenaManager; }
    public GameManager getGameManager() { return gameManager; }
    public GameRunner getGameRunner() { return gameRunner; }
    public ShopManager getShopManager() { return shopManager; }
    public ShopListener getShopListener() { return shopListener; }
    public PrivateRoomManager getPrivateRoomManager() { return privateRoomManager; }
    public PassManager getPassManager() { return passManager; }
}
