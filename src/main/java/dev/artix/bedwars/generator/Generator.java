package dev.artix.bedwars.generator;

import dev.artix.bedwars.team.TeamColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class Generator {
    private final Location location;
    private final GeneratorType type;
    private final TeamColor team; // null = mid/island neutral
    private int tier;
    private long lastDrop;
    private long intervalTicks;

    public Generator(Location location, GeneratorType type, TeamColor team) {
        this.location = location;
        this.type = type;
        this.team = team;
        this.tier = 1;
        this.lastDrop = 0;
        this.intervalTicks = 100;
    }

    public Location getLocation() { return location; }
    public GeneratorType getType() { return type; }
    public TeamColor getTeam() { return team; }
    public int getTier() { return tier; }
    public void setTier(int tier) { this.tier = tier; }
    public long getLastDrop() { return lastDrop; }
    public void setLastDrop(long lastDrop) { this.lastDrop = lastDrop; }
    public long getIntervalTicks() { return intervalTicks; }
    public void setIntervalTicks(long intervalTicks) { this.intervalTicks = intervalTicks; }

    public void drop() {
        if (location.getWorld() == null) return;
        ItemStack item = type.toItemStack();
        location.getWorld().dropItemNaturally(location.clone().add(0.5, 1, 0.5), item).setVelocity(new Vector(0, 0, 0));
    }
}
