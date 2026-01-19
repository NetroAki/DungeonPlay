package io.netroaki.dungeonplay.api.minigame;

import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.game.LootGame;

/**
 * Base class for platform-specific game network implementation
 */
public abstract class GameNetworkImpl {
    protected final Room room;
    protected final LootGame<?> game;

    public GameNetworkImpl(Room room, LootGame<?> game) {
        this.room = room;
        this.game = game;
    }

    /**
     * Send a message to a specific player
     */
    public abstract void sendToPlayer(Object player, String message);

    /**
     * Send a message to all players
     */
    public abstract void sendToAll(String message);

    /**
     * Register a network packet
     */
    public abstract void registerPacket(String id, Object packet);
    
    /**
     * Send a server packet to a specific player
     */
    public abstract void sendPacketToPlayer(Object player, Object packet);
    
    /**
     * Send a client packet to the server
     */
    public abstract void sendPacketToServer(Object packet);
}

