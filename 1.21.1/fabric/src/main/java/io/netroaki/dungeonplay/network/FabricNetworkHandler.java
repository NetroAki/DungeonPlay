package io.netroaki.dungeonplay.network;

import io.netroaki.dungeonplay.DungeonPlay;
import io.netroaki.dungeonplay.api.minigame.GameNetworkImpl;
import io.netroaki.dungeonplay.api.packet.ClientGamePacket;
import io.netroaki.dungeonplay.api.packet.ServerGamePacket;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.network.packet.CGameUpdatePacket;
import io.netroaki.dungeonplay.network.packet.SGameUpdatePacket;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Fabric-specific network handler implementation for 1.21.1
 */
public class FabricNetworkHandler implements PlatformNetworkHandler {
    public static final ResourceLocation S_UPDATE = ResourceLocation.fromNamespaceAndPath(DungeonPlay.MOD_ID,
            "s_update");
    public static final ResourceLocation C_UPDATE = ResourceLocation.fromNamespaceAndPath(DungeonPlay.MOD_ID,
            "c_update");

    private final GameNetworkImpl gameNetwork;
    private final Room room;
    private final LootGame<?> game;

    public FabricNetworkHandler(Room room, LootGame<?> game) {
        this.room = room;
        this.game = game;
        this.gameNetwork = new GameNetworkImpl(room, game) {
            @Override
            public void sendToPlayer(Object player, String message) {
                // TODO: Implement chat message
            }

            @Override
            public void sendToAll(String message) {
                // TODO: Implement chat message
            }

            @Override
            public void registerPacket(String id, Object packet) {
            }

            @Override
            public void sendPacketToPlayer(Object player, Object packet) {
                if (player instanceof ServerPlayer && packet instanceof ServerGamePacket) {
                    FabricNetworkHandler.this.sendToPlayer((ServerPlayer) player, (ServerGamePacket) packet);
                }
            }

            @Override
            public void sendPacketToServer(Object packet) {
                if (packet instanceof ClientGamePacket) {
                    FabricNetworkHandler.this.sendToServer((ClientGamePacket) packet);
                }
            }
        };
    }

    @Override
    public void initialize() {
    }

    @Override
    public void registerPackets() {
    }

    @Override
    public void sendToPlayer(ServerPlayer player, ServerGamePacket packet) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        new SGameUpdatePacket(room.getCoords(), packet).encode(buf);
        ServerPlayNetworking.send(player, S_UPDATE, buf);
    }

    @Override
    public void sendToRoom(Room room, ServerGamePacket packet) {
        // TODO: Implement room broadcasting
    }

    @Override
    public void sendToServer(ClientGamePacket packet) {
        ClientHelper.sendToServer(room.getCoords(), packet);
    }

    @Override
    public void sendToAll(String message) {
        gameNetwork.sendToAll(message);
    }

    @Override
    public GameNetworkImpl getGameNetwork() {
        return gameNetwork;
    }

    @Override
    public void dispose() {
    }

    public static void registerServerPackets() {
        ServerPlayNetworking.registerGlobalReceiver(C_UPDATE, (server, player, handler, buf, responseSender) -> {
            CGameUpdatePacket packet = CGameUpdatePacket.decode(buf);
            if (packet != null) {
                server.execute(() -> {
                    Room roomVal = RoomAccess.getRoom(packet.getCoords(), player.level());
                    if (roomVal != null) {
                        LootGame<?> game = RoomAccess.getGame(packet.getCoords(), player.level());
                        if (game != null) {
                            game.getNetworkHandler().getGameNetwork().onFeedbackPacket(player, packet.getGamePacket());
                        }
                    }
                });
            }
        });
    }

    public static void registerClientPackets() {
        ClientHelper.registerClientPackets();
    }

    private static class ClientHelper {
        static void sendToServer(RoomCoords coords, ClientGamePacket packet) {
            FriendlyByteBuf buf = PacketByteBufs.create();
            new CGameUpdatePacket(coords, packet).encode(buf);
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(C_UPDATE, buf);
        }

        static void registerClientPackets() {
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(S_UPDATE,
                    (client, handler, buf, responseSender) -> {
                        SGameUpdatePacket packet = SGameUpdatePacket.decode(buf);
                        if (packet != null) {
                            client.execute(() -> {
                                if (client.player != null) {
                                    Room roomVal = RoomAccess.getRoom(packet.getCoords(), client.player.level());
                                    if (roomVal != null) {
                                        LootGame<?> game = RoomAccess.getGame(packet.getCoords(),
                                                client.player.level());
                                        if (game != null) {
                                            game.getNetworkHandler().getGameNetwork()
                                                    .onUpdatePacket(packet.getGamePacket());
                                        }
                                    }
                                }
                            });
                        }
                    });
        }
    }
}