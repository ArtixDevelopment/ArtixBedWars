package dev.artix.bedwars.game;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.arena.Arena;
import dev.artix.bedwars.generator.Generator;
import dev.artix.bedwars.generator.GeneratorManager;
import dev.artix.bedwars.generator.GeneratorType;
import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;
import java.util.UUID;

public class GameRunner {
    private final BedWars plugin;

    public GameRunner(BedWars plugin) {
        this.plugin = plugin;
    }

    public void startCountdown(Game game) {
        if (game.getState() != GameState.WAITING && game.getState() != GameState.STARTING) return;
        int seconds = plugin.getConfig().getInt("countdown-start", 15);
        game.setState(GameState.STARTING);
        game.setCountdownSeconds(seconds);
        final int[] id = {-1};
        id[0] = Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, () -> {
            int left = game.getCountdownSeconds();
            if (left <= 0) {
                Bukkit.getScheduler().cancelTask(game.getCountdownTask());
                startGame(game);
                return;
            }
            if (left <= 5 || left % 5 == 0) {
                MessageUtil.broadcast(game, plugin.getMessages().getString("game-starting").replace("%time%", String.valueOf(left)));
            }
            game.setCountdownSeconds(left - 1);
        }, 20L, 20L);
        game.setCountdownTask(id[0]);
    }

    public void startGame(Game game) {
        game.setCountdownSeconds(0);
        game.setState(GameState.PLAYING);
        game.setStartTime(System.currentTimeMillis());
        MessageUtil.broadcast(game, plugin.getMessages().getString("game-start"));
        GeneratorManager genMgr = new GeneratorManager(plugin, game);
        game.setGeneratorManager(genMgr);
        Arena arena = game.getArena();
        int ironInterval = plugin.getConfig().getInt("generator.iron-base-interval", 20);
        int goldInterval = plugin.getConfig().getInt("generator.gold-base-interval", 40);
        int emeraldInterval = plugin.getConfig().getInt("generator.emerald-interval", 50);
        int diamondInterval = plugin.getConfig().getInt("generator.diamond-interval", 30);
        double midX = 0, midY = 64, midZ = 0;
        int count = 0;
        for (Team t : arena.getTeams().values()) {
            if (t.getSpawn() != null) {
                Location spawn = t.getSpawn();
                midX += spawn.getX();
                midY += spawn.getY();
                midZ += spawn.getZ();
                count++;
                Generator iron = new Generator(spawn.clone().add(2, 0, 0), GeneratorType.IRON, t.getColor());
                iron.setIntervalTicks(ironInterval);
                iron.setLastDrop(0);
                genMgr.addGenerator(iron);
                Generator gold = new Generator(spawn.clone().add(-2, 0, 0), GeneratorType.GOLD, t.getColor());
                gold.setIntervalTicks(goldInterval);
                gold.setLastDrop(0);
                genMgr.addGenerator(gold);
            }
        }
        if (count > 0 && arena.getTeams().values().iterator().next().getSpawn() != null) {
            Location mid = arena.getTeams().values().iterator().next().getSpawn().getWorld()
                    .getBlockAt((int)(midX / count), (int)(midY / count), (int)(midZ / count)).getLocation().add(0.5, 0, 0.5);
            Generator emerald = new Generator(mid.clone(), GeneratorType.EMERALD, null);
            emerald.setIntervalTicks(emeraldInterval);
            emerald.setLastDrop(0);
            genMgr.addGenerator(emerald);
            Generator diamond = new Generator(mid.clone().add(2, 0, 0), GeneratorType.DIAMOND, null);
            diamond.setIntervalTicks(diamondInterval);
            diamond.setLastDrop(0);
            genMgr.addGenerator(diamond);
        }
        for (UUID u : game.getPlayers()) {
            Player p = Bukkit.getPlayer(u);
            if (p != null && p.isOnline()) {
                Team t = game.getTeamByPlayer(u);
                if (t != null && t.getSpawn() != null) {
                    p.teleport(t.getSpawn());
                    p.setGameMode(GameMode.SURVIVAL);
                    p.getInventory().clear();
                    p.setHealth(20);
                    p.setFoodLevel(20);
                }
            }
        }
        BukkitTask upgradeTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (game.getState() != GameState.PLAYING) return;
            for (UUID u : game.getPlayers()) {
                Player p = Bukkit.getPlayer(u);
                Team t = game.getTeamByPlayer(u);
                if (p != null && p.isOnline() && t != null) applyTeamUpgrades(p, t);
            }
        }, 40L, 40L);
        game.setUpgradeTask(upgradeTask);
    }

    private void applyTeamUpgrades(Player p, Team t) {
        int sharpMax = plugin.getConfig().getInt("team-upgrades.sharpness-max", 2);
        int protMax = plugin.getConfig().getInt("team-upgrades.protection-max", 4);
        int hasteMax = plugin.getConfig().getInt("team-upgrades.haste-max", 2);
        int sharp = Math.min(sharpMax, t.getSharpnessLevel());
        int prot = Math.min(protMax, t.getProtectionLevel());
        int haste = Math.min(hasteMax, t.getHasteLevel());
        ItemStack hand = p.getInventory().getItemInHand();
        if (hand != null && hand.getType() != Material.AIR && (hand.getType().name().contains("SWORD") || hand.getType().name().contains("AXE"))) {
            if (sharp > 0) hand.addUnsafeEnchantment(Enchantment.DAMAGE_ALL, sharp);
        }
        for (ItemStack armor : p.getInventory().getArmorContents()) {
            if (armor != null && armor.getType() != Material.AIR && prot > 0) {
                armor.addUnsafeEnchantment(Enchantment.PROTECTION_ENVIRONMENTAL, prot);
            }
        }
        if (haste > 0) p.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, 60, haste - 1), true);
    }

    public void checkWin(Game game) {
        List<Team> alive = game.getAliveTeams();
        Team winner = null;
        if (alive.size() <= 1) {
            game.setState(GameState.ENDING);
            if (alive.size() == 1) {
                winner = alive.get(0);
                MessageUtil.broadcast(game, plugin.getMessages().getString("game-victory").replace("%team%", winner.getColor().getColoredName()));
                for (UUID u : game.getPlayers()) {
                    Player p = Bukkit.getPlayer(u);
                    if (p != null) {
                        if (winner.hasPlayer(u)) {
                            MessageUtil.send(p, plugin.getMessages().getString("game-victory").replace("%team%", winner.getColor().getColoredName()));
                        } else {
                            MessageUtil.send(p, plugin.getMessages().getString("game-defeat").replace("%team%", winner.getColor().getColoredName()));
                        }
                    }
                }
            }

            // XP do passe de batalha
            if (plugin.getPassManager() != null) {
                int baseXp = plugin.getConfig().getInt("pass.xp-per-game", 50);
                int killXp = plugin.getConfig().getInt("pass.xp-per-kill", 25);
                int finalXp = plugin.getConfig().getInt("pass.xp-per-final-kill", 40);
                int winXp = plugin.getConfig().getInt("pass.xp-per-win", 150);

                for (UUID u : game.getPlayers()) {
                    int xp = baseXp;
                    xp += game.getKills(u) * killXp;
                    xp += game.getFinalKills(u) * finalXp;
                    if (winner != null && winner.hasPlayer(u)) {
                        xp += winXp;
                    }
                    plugin.getPassManager().addXp(u, xp);
                }
                if (winner != null && plugin.getPassManager() != null) {
                    for (UUID u : winner.getPlayers()) {
                        plugin.getPassManager().addMissionProgress(u, "weekly", "wins_3", 1);
                    }
                }
            }

            int endTicks = plugin.getConfig().getInt("ending-time", 10) * 20;
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                for (UUID u : game.getPlayers()) {
                    Player p = Bukkit.getPlayer(u);
                    if (p != null) plugin.getGameManager().leave(p);
                }
                plugin.getGameManager().removeGame(game.getArena().getId());
            }, endTicks);
        }
    }

    public void scheduleRespawn(Player player, Game game) {
        Team t = game.getTeamByPlayer(player.getUniqueId());
        if (t == null || t.getSpawn() == null) return;
        int seconds = plugin.getConfig().getInt("respawn-time", 5);
        MessageUtil.send(player, plugin.getMessages().getString("respawn").replace("%time%", String.valueOf(seconds)));
    }
}
