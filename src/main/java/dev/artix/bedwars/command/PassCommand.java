package dev.artix.bedwars.command;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.pass.PassManager;
import dev.artix.bedwars.pass.PassProfile;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PassCommand implements CommandExecutor {

    private final BedWars plugin;

    public PassCommand(BedWars plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Este comando é apenas para jogadores.");
            return true;
        }
        Player p = (Player) sender;

        PassManager pm = plugin.getPassManager();

        if (args.length > 0 && "admin".equalsIgnoreCase(args[0])) {
            if (!p.hasPermission("bedwars.admin")) {
                MessageUtil.send(p, plugin.getMessages().getString("no-permission"));
                return true;
            }
            if (args.length >= 3 && "setseason".equalsIgnoreCase(args[1])) {
                try {
                    int id = Integer.parseInt(args[2]);
                    String name = args.length > 3 ? args[3].replace("_", " ") : ("Temporada " + id);
                    pm.setSeason(id, name);
                    MessageUtil.send(p, plugin.getMessages().getString("pass-admin-season-set")
                            .replace("%id%", String.valueOf(id)).replace("%name%", name));
                } catch (NumberFormatException e) {
                    MessageUtil.send(p, plugin.getMessages().getString("pass-admin-usage"));
                }
            } else {
                MessageUtil.send(p, plugin.getMessages().getString("pass-admin-usage"));
            }
            return true;
        }

        if (!p.hasPermission("artix.bedwars.passe")) {
            MessageUtil.send(p, plugin.getMessages().getString("no-permission"));
            return true;
        }

        if (args.length > 0 && "gui".equalsIgnoreCase(args[0])) {
            openPassGui(p);
            return true;
        }

        PassProfile profile = pm.getProfile(p.getUniqueId());

        int level = profile.getLevel();
        int xp = profile.getXp();
        int required = pm.getRequiredXp(level);
        double progress = required > 0 ? (double) xp / (double) required : 0.0;
        int bars = (int) Math.round(progress * 10.0);

        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            bar.append(i < bars ? "§a■" : "§7■");
        }

        boolean premium = p.hasPermission("artix.bedwars.pass.premium");

        MessageUtil.send(p, "&bPasse de Batalha &7(" + pm.getSeasonName() + "&7)");
        MessageUtil.send(p, "&fNível: &a" + level);
        MessageUtil.send(p, "&fXP: &a" + xp + "&7/&a" + required);
        String trackMsg = plugin.getMessages().getString(premium ? "pass-track-premium" : "pass-track-free");
        if (trackMsg != null && !trackMsg.isEmpty()) MessageUtil.send(p, trackMsg);
        else MessageUtil.send(p, premium ? "&fTrilha: &6Premium" : "&fTrilha: &aGrátis");
        p.sendMessage(bar.toString());
        return true;
    }

    private void openPassGui(Player p) {
        PassManager pm = plugin.getPassManager();
        PassProfile profile = pm.getProfile(p.getUniqueId());
        org.bukkit.inventory.Inventory inv = plugin.getServer().createInventory(null, 54,
                dev.artix.bedwars.util.MessageUtil.color(plugin.getMessages().getString("pass-title", "&bPasse de Batalha")));
        int level = profile.getLevel();
        int maxLevel = pm.getMaxLevel();
        for (int i = 1; i <= Math.min(45, maxLevel); i++) {
            org.bukkit.inventory.ItemStack item = new org.bukkit.inventory.ItemStack(
                    i <= level ? org.bukkit.Material.EMERALD_BLOCK : org.bukkit.Material.COAL_BLOCK, 1);
            org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(dev.artix.bedwars.util.MessageUtil.color(
                        (i <= level ? "&a" : "&7") + "Nível " + i));
                item.setItemMeta(meta);
            }
            inv.setItem(i - 1, item);
        }
        p.openInventory(inv);
    }
}

