package dev.artix.bedwars.game;

import dev.artix.bedwars.arena.Arena;
import dev.artix.bedwars.generator.GeneratorManager;
import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.team.TeamColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Game {
    private final Arena arena;
    private GameState state = GameState.WAITING;
    private final Set<UUID> players = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> kills = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> finalKills = new ConcurrentHashMap<>();
    private int countdownTask = -1;
    private int countdownSeconds;
    private BukkitTask generatorTask;
    private BukkitTask upgradeTask;
    private GeneratorManager generatorManager;
    private long startTime;

    public Game(Arena arena) {
        this.arena = arena;
    }

    public Arena getArena() { return arena; }
    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }
    public Set<UUID> getPlayers() { return players; }
    public boolean addPlayer(UUID uuid) { return players.add(uuid); }
    public boolean removePlayer(UUID uuid) { return players.remove(uuid); }
    public boolean hasPlayer(UUID uuid) { return players.contains(uuid); }
    public int getPlayerCount() { return players.size(); }

    public int getKills(UUID uuid) { return kills.getOrDefault(uuid, 0); }
    public void addKill(UUID uuid) { kills.merge(uuid, 1, Integer::sum); }
    public int getFinalKills(UUID uuid) { return finalKills.getOrDefault(uuid, 0); }
    public void addFinalKill(UUID uuid) { finalKills.merge(uuid, 1, Integer::sum); }

    public int getCountdownTask() { return countdownTask; }
    public void setCountdownTask(int id) { this.countdownTask = id; }
    public int getCountdownSeconds() { return countdownSeconds; }
    public void setCountdownSeconds(int countdownSeconds) { this.countdownSeconds = countdownSeconds; }

    public BukkitTask getGeneratorTask() { return generatorTask; }
    public void setGeneratorTask(BukkitTask t) { this.generatorTask = t; }
    public BukkitTask getUpgradeTask() { return upgradeTask; }
    public void setUpgradeTask(BukkitTask t) { this.upgradeTask = t; }
    public GeneratorManager getGeneratorManager() { return generatorManager; }
    public void setGeneratorManager(GeneratorManager m) { this.generatorManager = m; }

    public long getStartTime() { return startTime; }
    public void setStartTime(long startTime) { this.startTime = startTime; }

    public Team getTeamByPlayer(UUID uuid) {
        for (Team t : arena.getTeams().values()) {
            if (t.hasPlayer(uuid)) return t;
        }
        return null;
    }

    public List<Team> getAliveTeams() {
        List<Team> list = new ArrayList<>();
        for (Team t : arena.getTeams().values()) {
            if (t.getSize() > 0) {
                boolean allDead = true;
                for (UUID u : t.getPlayers()) {
                    Player p = org.bukkit.Bukkit.getPlayer(u);
                    if (p != null && p.isOnline()) { allDead = false; break; }
                }
                if (!allDead) list.add(t);
            }
        }
        return list;
    }

    public int getAliveTeamCount() {
        return getAliveTeams().size();
    }
}
