package io.netroaki.dungeonplay.network;

import io.netroaki.dungeonplay.DungeonPlay;
import io.netroaki.dungeonplay.api.minigame.GameNetworkImpl;
import io.netroaki.dungeonplay.api.packet.ClientGamePacket;
import io.netroaki.dungeonplay.api.packet.ServerGamePacket;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.network.packet.CGameUpdatePacket;
import io.netroaki.dungeonplay.network.packet.SGameUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Forge-specific network handler implementation
 */
public class ForgeNetworkHandler implements PlatformNetworkHandler {
    private static final String PROTOCOL_VERSION = "1";
    private static SimpleChannel CHANNEL;
    private static int packetId = 0;

    private final GameNetworkImpl gameNetwork;
    private final Room room;
    private final LootGame<?> game;

    public ForgeNetworkHandler(Room room, LootGame<?> game) {
        this.room = room;
        this.game = game;
        this.gameNetwork = new GameNetworkImpl(room, game) {
            @Override
            public void sendToPlayer(Object player, String message) {
                // TODO: Implement chat message
            }

            @Override
            public void sendToAll(String message) {
                // TODO: Implement broadcast
            }

            @Override
            public void registerPacket(String id, Object packet) {
            }

            @Override
            public void sendPacketToPlayer(Object player, Object packet) {
                if (player instanceof ServerPlayer && packet instanceof ServerGamePacket) {
                    ForgeNetworkHandler.this.sendToPlayer((ServerPlayer) player, (ServerGamePacket) packet);
                }
            }

            @Override
            public void sendPacketToServer(Object packet) {
                if (packet instanceof ClientGamePacket) {
                    ForgeNetworkHandler.this.sendToServer((ClientGamePacket) packet);
                }
            }
        };
    }

    @Override
    public void initialize() {
        init();
    }

    public static void init() {
        if (CHANNEL == null) {
            CHANNEL = NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(DungeonPlay.MOD_ID, "main"),
                    () -> PROTOCOL_VERSION,
                    PROTOCOL_VERSION::equals,
                    PROTOCOL_VERSION::equals);
            registerPacketsStatic();
        }
    }

    @Override
    public void registerPackets() {
        // Now handled statically
    }

    private static void registerPacketsStatic() {
        // Register SGameUpdatePacket (Server -> Client)
        CHANNEL.registerMessage(packetId++, SGameUpdatePacket.class,
                SGameUpdatePacket::encode,
                SGameUpdatePacket::decode,
                ForgeNetworkHandler::handleServerToClient);

        // Register CGameUpdatePacket (Client -> Server)
        CHANNEL.registerMessage(packetId++, CGameUpdatePacket.class,
                CGameUpdatePacket::encode,
                CGameUpdatePacket::decode,
                ForgeNetworkHandler::handleClientToServer);
    }

    private static void handleServerToClient(SGameUpdatePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            // Client-side handling
            // We need a way to access the client world/player which is platform specific
            // strictly speaking
            // But usually we can get dist executor or similar.
            // For now, let's look up the game via RoomAccess
            Room roomVal = RoomAccess.getRoom(packet.getCoords(), null); // Level is tricky on client side in shared
                                                                         // code
            if (roomVal != null) {
                LootGame<?> game = RoomAccess.getGame(packet.getCoords(), null);
                if (game != null) {
                    game.getNetworkHandler().getGameNetwork().onUpdatePacket(packet.getGamePacket());
                }
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleClientToServer(CGameUpdatePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                Room roomVal = RoomAccess.getRoom(packet.getCoords(), player.level());
                if (roomVal != null) {
                    LootGame<?> game = RoomAccess.getGame(packet.getCoords(), player.level());
                    if (game != null) {
                        game.getNetworkHandler().getGameNetwork().onFeedbackPacket(player, packet.getGamePacket());
                    }
                }
            }
        });
        context.setPacketHandled(true);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, ServerGamePacket packet) {
        if (CHANNEL != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SGameUpdatePacket(room.getCoords(), packet));
        }
    }

    @Override
    public void sendToRoom(Room room, ServerGamePacket packet) {
        if (CHANNEL != null) {
            // Basic implementation: send to all tracking the chunk of the room
            // This is an approximation of "room"
            CHANNEL.send(
                    PacketDistributor.TRACKING_CHUNK.with(() -> room.getCoords().containerPos().getWorldPosition()),
                    new SGameUpdatePacket(room.getCoords(), packet));
        }
    }

    @Override
    public void sendToServer(ClientGamePacket packet) {
        if (CHANNEL != null) {
            CHANNEL.sendToServer(new CGameUpdatePacket(room.getCoords(), packet));
        }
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
}