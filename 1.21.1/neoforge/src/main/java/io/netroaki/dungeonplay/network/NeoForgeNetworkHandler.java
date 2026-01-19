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
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * NeoForge-specific network handler implementation for 1.21.1
 */
public class NeoForgeNetworkHandler implements PlatformNetworkHandler {
    private static final String PROTOCOL_VERSION = "1";

    // Define Packet Types
    public static final CustomPacketPayload.Type<SGameUpdatePayload> S_UPDATE_TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(DungeonPlay.MOD_ID, "s_update"));
    public static final CustomPacketPayload.Type<CGameUpdatePayload> C_UPDATE_TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(DungeonPlay.MOD_ID, "c_update"));

    private final GameNetworkImpl gameNetwork;
    private final Room room;
    private final LootGame<?> game;

    public NeoForgeNetworkHandler(Room room, LootGame<?> game) {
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
                    NeoForgeNetworkHandler.this.sendToPlayer((ServerPlayer) player, (ServerGamePacket) packet);
                }
            }

            @Override
            public void sendPacketToServer(Object packet) {
                if (packet instanceof ClientGamePacket) {
                    NeoForgeNetworkHandler.this.sendToServer((ClientGamePacket) packet);
                }
            }
        };
    }

    @Override
    public void initialize() {
        // NeoForge registration happens via event bus, handled in
        // registerPackets(event) called from Mod class
    }

    @Override
    public void registerPackets() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        // Register SGameUpdatePayload (Server -> Client)
        registrar.playToClient(
                S_UPDATE_TYPE,
                SGameUpdatePayload.STREAM_CODEC,
                NeoForgeNetworkHandler::handleServerToClient);

        // Register CGameUpdatePayload (Client -> Server)
        registrar.playToServer(
                C_UPDATE_TYPE,
                CGameUpdatePayload.STREAM_CODEC,
                NeoForgeNetworkHandler::handleClientToServer);
    }

    private static void handleServerToClient(SGameUpdatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            // Client-side handling
            // Need to access client level safely. Using context.player().level() might work
            // depending on side
            // Or use DistExecutor equivalent if needed.
            // For now assuming context.player() returns client player on client side
            if (context.player() != null) {
                Room roomVal = RoomAccess.getRoom(payload.packet.getCoords(), context.player().level());
                if (roomVal != null) {
                    LootGame<?> game = RoomAccess.getGame(payload.packet.getCoords(), context.player().level());
                    if (game != null) {
                        game.getNetworkHandler().getGameNetwork().onUpdatePacket(payload.packet.getGamePacket());
                    }
                }
            }
        });
    }

    private static void handleClientToServer(CGameUpdatePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                Room roomVal = RoomAccess.getRoom(payload.packet.getCoords(), serverPlayer.level());
                if (roomVal != null) {
                    LootGame<?> game = RoomAccess.getGame(payload.packet.getCoords(), serverPlayer.level());
                    if (game != null) {
                        game.getNetworkHandler().getGameNetwork().onFeedbackPacket(serverPlayer,
                                payload.packet.getGamePacket());
                    }
                }
            }
        });
    }

    @Override
    public void sendToPlayer(ServerPlayer player, ServerGamePacket packet) {
        PacketDistributor.sendToPlayer(player, new SGameUpdatePayload(new SGameUpdatePacket(room.getCoords(), packet)));
    }

    @Override
    public void sendToRoom(Room room, ServerGamePacket packet) {
        // Basic approximation
        PacketDistributor.sendToPlayersTrackingChunk(room.getCoords().containerPos().getWorldPosition().atY(0),
                new SGameUpdatePayload(new SGameUpdatePacket(room.getCoords(), packet)));
    }

    @Override
    public void sendToServer(ClientGamePacket packet) {
        PacketDistributor.sendToServer(new CGameUpdatePayload(new CGameUpdatePacket(room.getCoords(), packet)));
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

    // --- Payload Wrappers ---

    public record SGameUpdatePayload(SGameUpdatePacket packet) implements CustomPacketPayload {
        public static final StreamCodec<FriendlyByteBuf, SGameUpdatePayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> payload.packet.encode(buf),
                buf -> new SGameUpdatePayload(SGameUpdatePacket.decode(buf)));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return S_UPDATE_TYPE;
        }
    }

    public record CGameUpdatePayload(CGameUpdatePacket packet) implements CustomPacketPayload {
        public static final StreamCodec<FriendlyByteBuf, CGameUpdatePayload> STREAM_CODEC = StreamCodec.of(
                (buf, payload) -> payload.packet.encode(buf),
                buf -> new CGameUpdatePayload(CGameUpdatePacket.decode(buf)));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return C_UPDATE_TYPE;
        }
    }
}