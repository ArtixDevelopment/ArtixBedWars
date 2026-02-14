package dev.artix.bedwars.generator;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;

public class GeneratorManager {
    private final Game game;
    private final List<Generator> generators = new ArrayList<>();
    private BukkitTask task;
    private long currentTick;

    public GeneratorManager(BedWars plugin, Game game) {
        this.game = game;
        int ironBase = plugin.getConfig().getInt("generator.iron-base-interval", 20);
        int goldBase = plugin.getConfig().getInt("generator.gold-base-interval", 40);
        int emerald = plugin.getConfig().getInt("generator.emerald-interval", 50);
        int diamond = plugin.getConfig().getInt("generator.diamond-interval", 30);
        currentTick = 0;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    public void tick() {
        currentTick++;
        for (Generator g : generators) {
            if (currentTick - g.getLastDrop() >= g.getIntervalTicks()) {
                g.setLastDrop(currentTick);
                g.drop();
            }
        }
    }

    public void cancel() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void addGenerator(Generator g) {
        generators.add(g);
    }

    public List<Generator> getGenerators() {
        return generators;
    }
}
