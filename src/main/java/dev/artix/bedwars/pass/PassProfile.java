package dev.artix.bedwars.pass;

import java.util.UUID;

public class PassProfile {
    private final UUID uuid;
    private int level;
    private int xp;
    private int seasonId;

    public PassProfile(UUID uuid, int level, int xp, int seasonId) {
        this.uuid = uuid;
        this.level = level;
        this.xp = xp;
        this.seasonId = seasonId;
    }

    public UUID getUuid() { return uuid; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }
    public int getSeasonId() { return seasonId; }
    public void setSeasonId(int seasonId) { this.seasonId = seasonId; }
}

