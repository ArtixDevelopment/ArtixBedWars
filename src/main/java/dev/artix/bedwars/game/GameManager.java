package dev.artix.bedwars.game;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.arena.Arena;
import dev.artix.bedwars.arena.ArenaManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameManager {
    private final BedWars plugin;
    private final ArenaManager arenaManager;
    private final Map<String, Game> games = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerArena = new ConcurrentHashMap<>();

    public GameManager(BedWars plugin) {
        this.plugin = plugin;
        this.arenaManager = plugin.getArenaManager();
    }

    public Game getGame(String arenaId) {
        return games.get(arenaId);
    }

    public Game getGameByPlayer(UUID uuid) {
        String id = playerArena.get(uuid);
        return id != null ? games.get(id) : null;
    }

    public String getArenaIdByPlayer(UUID uuid) {
        return playerArena.get(uuid);
    }

    public boolean isInGame(UUID uuid) {
        return playerArena.containsKey(uuid);
    }

    public boolean join(Player player, String arenaId) {
        if (playerArena.containsKey(player.getUniqueId())) return false;
        Arena arena = arenaManager.getArena(arenaId);
        if (arena == null) return false;
        Game game = games.get(arenaId);
        if (game == null) {
            game = new Game(arena);
            arena.resetTeams();
            games.put(arenaId, game);
        }
        if (game.getState() != GameState.WAITING && game.getState() != GameState.STARTING) return false;
        int max = plugin.getConfig().getInt("max-players", 16);
        if (game.getPlayerCount() >= max) return false;
        game.addPlayer(player.getUniqueId());
        playerArena.put(player.getUniqueId(), arenaId);
        TeamAssigner.assign(player, game);
        plugin.getServer().getPluginManager().callEvent(new GameJoinEvent(player, game));
        int min = plugin.getConfig().getInt("min-players", 2);
        if (game.getState() == GameState.WAITING && game.getPlayerCount() >= min) {
            plugin.getGameRunner().startCountdown(game);
        }
        return true;
    }

    /**
     * Entra em uma partida de sala privada (chave separada do jogo público).
     * Não inicia countdown automaticamente; o host inicia com /sala iniciar.
     */
    public boolean joinPrivate(Player player, String gameKey, String arenaId) {
        if (playerArena.containsKey(player.getUniqueId())) return false;
        Arena arena = arenaManager.getArena(arenaId);
        if (arena == null) return false;
        Game game = games.get(gameKey);
        if (game == null) {
            game = new Game(arena);
            arena.resetTeams();
            games.put(gameKey, game);
        }
        if (game.getState() != GameState.WAITING && game.getState() != GameState.STARTING) return false;
        int max = plugin.getConfig().getInt("max-players", 16);
        if (game.getPlayerCount() >= max) return false;
        game.addPlayer(player.getUniqueId());
        playerArena.put(player.getUniqueId(), gameKey);
        TeamAssigner.assign(player, game);
        plugin.getServer().getPluginManager().callEvent(new GameJoinEvent(player, game));
        return true;
    }

    public void leave(Player player) {
        String arenaId = playerArena.remove(player.getUniqueId());
        if (arenaId == null) return;
        Game game = games.get(arenaId);
        if (game != null) {
            game.removePlayer(player.getUniqueId());
            dev.artix.bedwars.team.Team t = game.getTeamByPlayer(player.getUniqueId());
            if (t != null) t.removePlayer(player.getUniqueId());
            plugin.getServer().getPluginManager().callEvent(new GameLeaveEvent(player, game));
            teleportToLobby(player);
            if (game.getPlayerCount() == 0) {
                game.setState(GameState.WAITING);
                if (game.getGeneratorManager() != null) game.getGeneratorManager().cancel();
                if (game.getGeneratorTask() != null) game.getGeneratorTask().cancel();
                if (game.getUpgradeTask() != null) game.getUpgradeTask().cancel();
                games.remove(arenaId);
            } else if (game.getState() == GameState.PLAYING && game.getAliveTeamCount() <= 1) {
                plugin.getGameRunner().checkWin(game);
            }
        }
    }

    public void removeGame(String arenaId) {
        Game g = games.get(arenaId);
        if (g != null) {
            if (g.getUpgradeTask() != null) g.getUpgradeTask().cancel();
            for (UUID u : g.getPlayers()) playerArena.remove(u);
        }
        games.remove(arenaId);
    }

    public Map<UUID, String> getPlayerArenaMap() {
        return playerArena;
    }

    private void teleportToLobby(Player player) {
        String worldName = plugin.getConfig().getString("lobby-world", "world");
        World world = Bukkit.getWorld(worldName);
        if (world == null) return;
        double x = plugin.getConfig().getDouble("lobby-spawn.x", 0);
        double y = plugin.getConfig().getDouble("lobby-spawn.y", 64);
        double z = plugin.getConfig().getDouble("lobby-spawn.z", 0);
        float yaw = (float) plugin.getConfig().getDouble("lobby-spawn.yaw", 0);
        float pitch = (float) plugin.getConfig().getDouble("lobby-spawn.pitch", 0);
        player.teleport(new Location(world, x, y, z, yaw, pitch));
    }
}
