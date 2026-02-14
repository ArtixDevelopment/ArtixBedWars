package dev.artix.bedwars.command;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.arena.Arena;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.game.GameState;
import dev.artix.bedwars.team.Team;
import dev.artix.bedwars.team.TeamColor;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public class BedWarsCommand implements CommandExecutor {
    private final BedWars plugin;

    public BedWarsCommand(BedWars plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String prefix = plugin.getMessages().getString("prefix", "&8[&cBedWars&8] ");
        if (args.length == 0) {
            send(sender, plugin.getMessages().getString("cmd-usage"));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "join":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(MessageUtil.color(prefix + plugin.getMessages().getString("player-only")));
                    return true;
                }
                if (args.length < 2) {
                    MessageUtil.send((Player) sender, "&eUso: /bw join <arena>");
                    return true;
                }
                Player p = (Player) sender;
                if (plugin.getGameManager().isInGame(p.getUniqueId())) {
                    MessageUtil.send(p, plugin.getMessages().getString("arena-already-in-game"));
                    return true;
                }
                Arena arena = plugin.getArenaManager().getArena(args[1]);
                if (arena == null) {
                    MessageUtil.send(p, plugin.getMessages().getString("arena-not-found"));
                    return true;
                }
                if (!plugin.getGameManager().join(p, args[1])) {
                    MessageUtil.send(p, plugin.getMessages().getString("arena-full"));
                    return true;
                }
                MessageUtil.send(p, plugin.getMessages().getString("arena-join").replace("%arena%", arena.getDisplayName()));
                p.teleport(arena.getLobbySpawn() != null ? arena.getLobbySpawn() : p.getWorld().getSpawnLocation());
                return true;
            case "leave":
                if (!(sender instanceof Player)) {
                    sender.sendMessage(MessageUtil.color(prefix + plugin.getMessages().getString("player-only")));
                    return true;
                }
                p = (Player) sender;
                if (!plugin.getGameManager().isInGame(p.getUniqueId())) {
                    MessageUtil.send(p, "&cVocê não está em nenhuma partida.");
                    return true;
                }
                plugin.getGameManager().leave(p);
                MessageUtil.send(p, plugin.getMessages().getString("arena-leave"));
                return true;
            case "list":
                StringBuilder list = new StringBuilder("&eArenas: ");
                for (String id : plugin.getArenaManager().getArenaIds()) {
                    Game g = plugin.getGameManager().getGame(id);
                    int in = g != null ? g.getPlayerCount() : 0;
                    int max = plugin.getConfig().getInt("max-players", 16);
                    list.append("&a").append(id).append(" &7(").append(in).append("/").append(max).append(") ");
                }
                send(sender, list.toString());
                return true;
            case "start":
                if (!sender.hasPermission("bedwars.admin")) {
                    send(sender, plugin.getMessages().getString("no-permission"));
                    return true;
                }
                if (!(sender instanceof Player)) return true;
                p = (Player) sender;
                Game game = plugin.getGameManager().getGameByPlayer(p.getUniqueId());
                if (game == null && args.length >= 2) {
                    game = plugin.getGameManager().getGame(args[1]);
                }
                if (game != null && (game.getState() == GameState.WAITING || game.getState() == GameState.STARTING)) {
                    plugin.getGameRunner().startGame(game);
                }
                return true;
            case "create":
                if (!sender.hasPermission("bedwars.admin")) {
                    send(sender, plugin.getMessages().getString("no-permission"));
                    return true;
                }
                if (args.length < 2) {
                    send(sender, "&eUso: /bw create <nome>");
                    return true;
                }
                plugin.getArenaManager().createArena(args[1]);
                send(sender, "&aArena " + args[1] + " criada. Use /bw setlobby, /bw setspawn <time>, /bw setbed <time> nesta arena.");
                return true;
            case "setlobby":
                if (!sender.hasPermission("bedwars.admin") || !(sender instanceof Player)) return true;
                p = (Player) sender;
                game = plugin.getGameManager().getGameByPlayer(p.getUniqueId());
                Arena arLobby = game != null ? game.getArena() : (args.length >= 2 ? plugin.getArenaManager().getArena(args[1]) : null);
                if (arLobby != null) {
                    arLobby.setLobbySpawn(p.getLocation());
                    arLobby.setWorldName(p.getWorld().getName());
                    plugin.getArenaManager().saveArena(arLobby);
                    send(sender, "&aLobby da arena " + arLobby.getDisplayName() + " definido.");
                } else send(sender, "&cUso: /bw setlobby [arena] (ou esteja em uma partida)");
                return true;
            case "setspawn":
                if (!sender.hasPermission("bedwars.admin") || !(sender instanceof Player) || args.length < 2) return true;
                p = (Player) sender;
                TeamColor tc = TeamColor.fromString(args[1]);
                if (tc == null) { send(sender, "&cTime inválido. Use: RED, BLUE, GREEN, YELLOW, etc."); return true; }
                String aid = args.length >= 3 ? args[2] : null;
                if (aid == null) { game = plugin.getGameManager().getGameByPlayer(p.getUniqueId()); aid = game != null ? game.getArena().getId() : null; }
                else game = plugin.getGameManager().getGame(aid);
                Arena ar = plugin.getArenaManager().getArena(aid != null ? aid : (game != null ? game.getArena().getId() : null));
                if (ar == null && aid != null) ar = plugin.getArenaManager().getArena(aid);
                if (ar == null) { send(sender, "&cEspecifique uma arena: /bw setspawn " + args[1] + " <arena>"); return true; }
                Team t = ar.getTeam(tc);
                if (t == null) { t = new Team(tc); ar.addTeam(tc, t); }
                t.setSpawn(p.getLocation());
                if (ar.getWorldName() == null) ar.setWorldName(p.getWorld().getName());
                plugin.getArenaManager().saveArena(ar);
                send(sender, "&aSpawn do time " + tc.getColoredName() + " &adefinido.");
                return true;
            case "setbed":
                if (!sender.hasPermission("bedwars.admin") || !(sender instanceof Player) || args.length < 2) return true;
                p = (Player) sender;
                tc = TeamColor.fromString(args[1]);
                if (tc == null) { send(sender, "&cTime inválido."); return true; }
                aid = args.length >= 3 ? args[2] : null;
                game = aid != null ? plugin.getGameManager().getGame(aid) : plugin.getGameManager().getGameByPlayer(p.getUniqueId());
                ar = plugin.getArenaManager().getArena(aid != null ? aid : (game != null ? game.getArena().getId() : null));
                if (ar == null && aid != null) ar = plugin.getArenaManager().getArena(aid);
                if (ar == null) { send(sender, "&cEspecifique uma arena."); return true; }
                t = ar.getTeam(tc);
                if (t == null) { t = new Team(tc); ar.addTeam(tc, t); }
                org.bukkit.block.Block target = p.getTargetBlock(Collections.<Material>emptySet(), 5);
                if (target != null && target.getType() == org.bukkit.Material.BED) {
                    t.setBedHead(target.getLocation());
                    for (org.bukkit.block.BlockFace face : new org.bukkit.block.BlockFace[]{ org.bukkit.block.BlockFace.NORTH, org.bukkit.block.BlockFace.SOUTH, org.bukkit.block.BlockFace.EAST, org.bukkit.block.BlockFace.WEST }) {
                        org.bukkit.block.Block other = target.getRelative(face);
                        if (other.getType() == org.bukkit.Material.BED) { t.setBedFoot(other.getLocation()); break; }
                    }
                    plugin.getArenaManager().saveArena(ar);
                    send(sender, "&aCama do time " + tc.getColoredName() + " &adefinida.");
                } else send(sender, "&cOlhe para uma cama e use /bw setbed " + args[1]);
                return true;
            default:
                send(sender, plugin.getMessages().getString("cmd-usage"));
                return true;
        }
    }

    private void send(CommandSender s, String msg) {
        s.sendMessage(MessageUtil.color(plugin.getMessages().getString("prefix", "&8[&cBedWars&8] ") + msg));
    }
}
