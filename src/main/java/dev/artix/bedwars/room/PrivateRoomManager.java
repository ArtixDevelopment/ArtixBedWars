package dev.artix.bedwars.room;

import dev.artix.bedwars.BedWars;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PrivateRoomManager {
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 5;
    private final Random random = new Random();

    private final BedWars plugin;
    private final Map<String, PrivateRoom> roomsByCode = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerToCode = new ConcurrentHashMap<>();

    public PrivateRoomManager(BedWars plugin) {
        this.plugin = plugin;
    }

    public PrivateRoom createRoom(Player host) {
        if (playerToCode.containsKey(host.getUniqueId())) return null;
        String code = generateCode();
        PrivateRoom room = new PrivateRoom(code, host.getUniqueId());
        roomsByCode.put(code, room);
        playerToCode.put(host.getUniqueId(), code);
        return room;
    }

    public PrivateRoom getRoomByCode(String code) {
        return code != null ? roomsByCode.get(code.toUpperCase()) : null;
    }

    public PrivateRoom getRoomByPlayer(UUID uuid) {
        String code = playerToCode.get(uuid);
        return code != null ? roomsByCode.get(code) : null;
    }

    public String getRoomCode(UUID uuid) {
        return playerToCode.get(uuid);
    }

    public void removeRoom(String code) {
        PrivateRoom room = roomsByCode.remove(code);
        if (room != null) {
            for (UUID u : room.getPlayers()) playerToCode.remove(u);
        }
    }

    public void leaveRoom(UUID uuid) {
        String code = playerToCode.remove(uuid);
        if (code == null) return;
        PrivateRoom room = roomsByCode.get(code);
        if (room != null) {
            room.removePlayer(uuid);
            if (room.getPlayerCount() == 0) roomsByCode.remove(code);
            else if (room.isHost(uuid)) {
                for (UUID u : room.getPlayers()) playerToCode.remove(u);
                roomsByCode.remove(code);
            }
        }
    }

    public boolean joinRoom(Player player, String code) {
        if (playerToCode.containsKey(player.getUniqueId())) return false;
        PrivateRoom room = getRoomByCode(code);
        if (room == null) return false;
        int max = plugin.getConfig().getInt("max-players", 16);
        if (room.getPlayerCount() >= max) return false;
        room.addPlayer(player.getUniqueId());
        playerToCode.put(player.getUniqueId(), code);
        return true;
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        String code = sb.toString();
        return roomsByCode.containsKey(code) ? generateCode() : code;
    }
}
