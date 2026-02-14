package dev.artix.bedwars.game;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class GameLeaveEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final Game game;

    public GameLeaveEvent(Player player, Game game) {
        this.player = player;
        this.game = game;
    }

    public Player getPlayer() { return player; }
    public Game getGame() { return game; }

    @Override
    public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
