package io.netroaki.dungeonplay.network;

import io.netroaki.dungeonplay.api.minigame.GameNetworkImpl;
import io.netroaki.dungeonplay.api.packet.ClientGamePacket;
import io.netroaki.dungeonplay.api.packet.ServerGamePacket;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.game.LootGame;

/**
 * Fabric-specific network handler implementation
 */
public class FabricNetworkHandler extends PlatformNetworkHandler {
    
    public FabricNetworkHandler(Room room, LootGame<?> game) {
        super(room, game);
    }
    
    @Override
    public void initializeChannel() {
        // Simple implementation for now - will be expanded with proper Fabric networking
    }
    
    @Override
    public void registerGamePackets() {
        // Register game-specific packets
    }
    
    @Override
    public void sendToPlayer(Object player, String message) {
        // Fabric-specific implementation
    }
    
    @Override
    public void sendToAll(String message) {
        // Fabric-specific implementation
    }
    
    @Override
    public void registerPacket(String id, Object packet) {
        // Fabric-specific implementation
    }
    
    @Override
    public void sendPacketToPlayer(Object player, Object packet) {
        // Fabric-specific implementation
    }
    
    @Override
    public void sendPacketToServer(Object packet) {
        // Fabric-specific implementation
    }
}