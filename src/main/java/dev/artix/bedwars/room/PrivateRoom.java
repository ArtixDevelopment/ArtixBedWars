package dev.artix.bedwars.room;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PrivateRoom {
    private final String code;
    private final UUID host;
    private final Set<UUID> players = ConcurrentHashMap.newKeySet();
    private String arenaId;

    public PrivateRoom(String code, UUID host) {
        this.code = code;
        this.host = host;
        this.players.add(host);
    }

    public String getCode() { return code; }
    public UUID getHost() { return host; }
    public Set<UUID> getPlayers() { return players; }
    public String getArenaId() { return arenaId; }
    public void setArenaId(String arenaId) { this.arenaId = arenaId; }

    public boolean isHost(UUID uuid) { return host.equals(uuid); }
    public boolean addPlayer(UUID uuid) { return players.add(uuid); }
    public boolean removePlayer(UUID uuid) { return players.remove(uuid); }
    public boolean hasPlayer(UUID uuid) { return players.contains(uuid); }
    public int getPlayerCount() { return players.size(); }

    /** Chave usada no GameManager para esta sala (evita misturar com jogo público). */
    public String getGameKey() { return "sala_" + code; }
}
