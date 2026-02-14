package dev.artix.bedwars.command;

import dev.artix.bedwars.BedWars;
import dev.artix.bedwars.game.Game;
import dev.artix.bedwars.room.PrivateRoom;
import dev.artix.bedwars.room.PrivateRoomManager;
import dev.artix.bedwars.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class SalaCommand implements CommandExecutor {

    public static final String PERMISSION = "artix.bedwars.salaprivada";

    private final BedWars plugin;
    private final PrivateRoomManager roomManager;

    public SalaCommand(BedWars plugin) {
        this.plugin = plugin;
        this.roomManager = plugin.getPrivateRoomManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            MessageUtil.send(sender instanceof Player ? (Player) sender : null, plugin.getMessages().getString("no-permission"));
            return true;
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage(MessageUtil.color(plugin.getMessages().getString("prefix", "") + plugin.getMessages().getString("player-only")));
            return true;
        }
        Player p = (Player) sender;

        if (args.length == 0) {
            sendUsage(p);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "criar":
            case "create": {
                if (plugin.getGameManager().isInGame(p.getUniqueId())) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-already-in-game"));
                    return true;
                }
                PrivateRoom room = roomManager.createRoom(p);
                if (room == null) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-already-in-room"));
                    return true;
                }
                String arenaId = args.length >= 2 ? args[1] : null;
                if (arenaId != null && plugin.getArenaManager().getArena(arenaId) != null) {
                    room.setArenaId(arenaId);
                }
                MessageUtil.send(p, plugin.getMessages().getString("sala-created").replace("%code%", room.getCode()));
                return true;
            }
            case "entrar":
            case "join": {
                if (args.length < 2) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-usage-enter"));
                    return true;
                }
                if (plugin.getGameManager().isInGame(p.getUniqueId())) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-already-in-game"));
                    return true;
                }
                String code = args[1].toUpperCase();
                if (!roomManager.joinRoom(p, code)) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-enter-fail"));
                    return true;
                }
                MessageUtil.send(p, plugin.getMessages().getString("sala-enter").replace("%code%", code));
                return true;
            }
            case "sair":
            case "leave": {
                PrivateRoom room = roomManager.getRoomByPlayer(p.getUniqueId());
                if (room == null) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-not-in-room"));
                    return true;
                }
                roomManager.leaveRoom(p.getUniqueId());
                MessageUtil.send(p, plugin.getMessages().getString("sala-left"));
                return true;
            }
            case "iniciar":
            case "start": {
                PrivateRoom room = roomManager.getRoomByPlayer(p.getUniqueId());
                if (room == null || !room.isHost(p.getUniqueId())) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-only-host"));
                    return true;
                }
                String arenaId = room.getArenaId();
                if (arenaId == null) arenaId = args.length >= 2 ? args[1] : null;
                if (arenaId == null || plugin.getArenaManager().getArena(arenaId) == null) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-set-arena"));
                    return true;
                }
                room.setArenaId(arenaId);
                String gameKey = room.getGameKey();
                for (UUID u : room.getPlayers()) {
                    Player member = Bukkit.getPlayer(u);
                    if (member != null && member.isOnline()) {
                        plugin.getGameManager().joinPrivate(member, gameKey, arenaId);
                    }
                }
                Game game = plugin.getGameManager().getGame(gameKey);
                if (game != null) {
                    plugin.getGameRunner().startCountdown(game);
                    MessageUtil.send(p, plugin.getMessages().getString("sala-started"));
                }
                roomManager.removeRoom(room.getCode());
                return true;
            }
            case "listar":
            case "list": {
                PrivateRoom room = roomManager.getRoomByPlayer(p.getUniqueId());
                if (room == null) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-not-in-room"));
                    return true;
                }
                StringBuilder list = new StringBuilder(plugin.getMessages().getString("sala-list-header", "&eJogadores: "));
                for (UUID u : room.getPlayers()) {
                    Player member = Bukkit.getPlayer(u);
                    String name = member != null ? member.getName() : Bukkit.getOfflinePlayer(u).getName();
                    list.append(room.isHost(u) ? "&c" : "&f").append(name).append("&7, ");
                }
                MessageUtil.send(p, list.substring(0, list.length() - 2));
                return true;
            }
            case "fechar":
            case "close": {
                PrivateRoom room = roomManager.getRoomByPlayer(p.getUniqueId());
                if (room == null || !room.isHost(p.getUniqueId())) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-only-host"));
                    return true;
                }
                roomManager.removeRoom(room.getCode());
                MessageUtil.send(p, plugin.getMessages().getString("sala-closed"));
                return true;
            }
            case "codigo":
            case "code": {
                PrivateRoom room = roomManager.getRoomByPlayer(p.getUniqueId());
                if (room == null) {
                    MessageUtil.send(p, plugin.getMessages().getString("sala-not-in-room"));
                    return true;
                }
                MessageUtil.send(p, plugin.getMessages().getString("sala-code").replace("%code%", room.getCode()));
                return true;
            }
            default:
                sendUsage(p);
                return true;
        }
    }

    private void sendUsage(Player p) {
        String msg = plugin.getMessages().getString("sala-usage", "sala-usage");
        if (msg.equals("sala-usage")) {
            MessageUtil.send(p, "&e/sala criar [arena] - Criar sala privada\n&e/sala entrar <codigo> - Entrar na sala\n&e/sala sair - Sair da sala\n&e/sala iniciar [arena] - Iniciar partida (host)\n&e/sala listar - Ver jogadores\n&e/sala fechar - Fechar sala (host)\n&e/sala codigo - Ver código da sala");
        } else {
            MessageUtil.send(p, msg);
        }
    }
}
