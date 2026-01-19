package io.netroaki.dungeonplay.network.packet;

import io.netroaki.dungeonplay.api.packet.GamePacketRegistry;
import io.netroaki.dungeonplay.api.packet.ServerGamePacket;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netty.buffer.ByteBuf;

public class SGameUpdatePacket {
    private final RoomCoords coords;
    private final ServerGamePacket gamePacket;

    public SGameUpdatePacket(RoomCoords coords, ServerGamePacket gamePacket) {
        this.coords = coords;
        this.gamePacket = gamePacket;
    }

    public RoomCoords getCoords() {
        return coords;
    }

    public ServerGamePacket getGamePacket() {
        return gamePacket;
    }

    public void encode(ByteBuf buf) {
        coords.write(buf);
        String id = gamePacket.getId();
        // Write string length + string (Netty doesn't have writeUtf helper like
        // PacketByteBuf?)
        // Actually PacketByteBuf.writeString calls writeUtf8.
        // We might need a helper if we are strictly using ByteBuf.
        // But since we are in Minecraft env, we can expect PacketByteBuf usually.
        // However, this is shared code.
        // Let's assume standard UTF-8 writing.
        writeString(buf, id);

        // Write packet data
        ByteBuf data = gamePacket.toBytes();
        int length = data.readableBytes();
        buf.writeInt(length);
        buf.writeBytes(data);
    }

    public static SGameUpdatePacket decode(ByteBuf buf) {
        RoomCoords coords = RoomCoords.read(buf);
        String id = readString(buf);

        ServerGamePacket packet = GamePacketRegistry.createServerPacket(id);
        if (packet != null) {
            int length = buf.readInt();
            ByteBuf data = buf.readBytes(length);
            packet.fromBytes(data);
            return new SGameUpdatePacket(coords, packet);
        }
        return null;
    }

    // Helper for string IO on raw ByteBuf if needed, or we rely on it being wrapped
    private static void writeString(ByteBuf buf, String str) {
        byte[] bytes = str.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        buf.writeInt(bytes.length);
        buf.writeBytes(bytes);
    }

    private static String readString(ByteBuf buf) {
        int length = buf.readInt();
        byte[] bytes = new byte[length];
        buf.readBytes(bytes);
        return new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
    }
}
