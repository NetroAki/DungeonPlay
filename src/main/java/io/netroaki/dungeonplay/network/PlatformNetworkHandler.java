package io.netroaki.dungeonplay.network;

import io.netroaki.dungeonplay.api.minigame.GameNetworkImpl;
import io.netroaki.dungeonplay.api.packet.ClientGamePacket;
import io.netroaki.dungeonplay.api.packet.ServerGamePacket;
import io.netroaki.dungeonplay.api.room.Room;
import net.minecraft.server.level.ServerPlayer;

/**
 * Platform-agnostic network handler interface
 */
public interface PlatformNetworkHandler {
    void initialize();

    void registerPackets();

    void sendToPlayer(ServerPlayer player, ServerGamePacket packet);

    void sendToRoom(Room room, ServerGamePacket packet);

    void sendToServer(ClientGamePacket packet);

    void sendToAll(String message);

    GameNetworkImpl getGameNetwork();

    void dispose();
}