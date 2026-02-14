package dev.artix.bedwars.team;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Team {
    private final TeamColor color;
    private final Set<UUID> players = ConcurrentHashMap.newKeySet();
    private Location spawn;
    private Location bedHead;
    private Location bedFoot;
    private boolean bedDestroyed;
    private int sharpnessLevel;
    private int protectionLevel;
    private int hasteLevel;
    private int forgeLevel;
    private boolean healPool;
    private int trapsActivated;

    public Team(TeamColor color) {
        this.color = color;
        this.bedDestroyed = false;
        this.sharpnessLevel = 0;
        this.protectionLevel = 0;
        this.hasteLevel = 0;
        this.forgeLevel = 0;
        this.healPool = false;
        this.trapsActivated = 0;
    }

    public TeamColor getColor() { return color; }
    public Set<UUID> getPlayers() { return players; }
    public boolean addPlayer(UUID uuid) { return players.add(uuid); }
    public boolean removePlayer(UUID uuid) { return players.remove(uuid); }
    public boolean hasPlayer(UUID uuid) { return players.contains(uuid); }
    public int getSize() { return players.size(); }
    public boolean isEmpty() { return players.isEmpty(); }

    public Location getSpawn() { return spawn; }
    public void setSpawn(Location spawn) { this.spawn = spawn; }

    public Location getBedHead() { return bedHead; }
    public void setBedHead(Location bedHead) { this.bedHead = bedHead; }
    public Location getBedFoot() { return bedFoot; }
    public void setBedFoot(Location bedFoot) { this.bedFoot = bedFoot; }

    public boolean isBedDestroyed() { return bedDestroyed; }
    public void setBedDestroyed(boolean bedDestroyed) { this.bedDestroyed = bedDestroyed; }

    public int getSharpnessLevel() { return sharpnessLevel; }
    public void setSharpnessLevel(int level) { this.sharpnessLevel = level; }
    public int getProtectionLevel() { return protectionLevel; }
    public void setProtectionLevel(int level) { this.protectionLevel = level; }
    public int getHasteLevel() { return hasteLevel; }
    public void setHasteLevel(int level) { this.hasteLevel = level; }
    public int getForgeLevel() { return forgeLevel; }
    public void setForgeLevel(int level) { this.forgeLevel = level; }
    public boolean hasHealPool() { return healPool; }
    public void setHealPool(boolean healPool) { this.healPool = healPool; }
    public int getTrapsActivated() { return trapsActivated; }
    public void setTrapsActivated(int n) { this.trapsActivated = n; }

    public boolean isBedLocation(Location loc) {
        if (loc == null) return false;
        if (bedHead != null && sameBlock(bedHead, loc)) return true;
        if (bedFoot != null && sameBlock(bedFoot, loc)) return true;
        return false;
    }

    private boolean sameBlock(Location a, Location b) {
        return a.getWorld().equals(b.getWorld())
                && a.getBlockX() == b.getBlockX()
                && a.getBlockY() == b.getBlockY()
                && a.getBlockZ() == b.getBlockZ();
    }
}
