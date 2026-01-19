package io.netroaki.dungeonplay.network.packet;

import io.netroaki.dungeonplay.api.packet.ClientGamePacket;
import io.netroaki.dungeonplay.api.packet.GamePacketRegistry;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netty.buffer.ByteBuf;

public class CGameUpdatePacket {
    private final RoomCoords coords;
    private final ClientGamePacket gamePacket;

    public CGameUpdatePacket(RoomCoords coords, ClientGamePacket gamePacket) {
        this.coords = coords;
        this.gamePacket = gamePacket;
    }

    public RoomCoords getCoords() {
        return coords;
    }

    public ClientGamePacket getGamePacket() {
        return gamePacket;
    }

    public void encode(ByteBuf buf) {
        coords.write(buf);
        String id = gamePacket.getId();
        writeString(buf, id);

        ByteBuf data = gamePacket.toBytes();
        int length = data.readableBytes();
        buf.writeInt(length);
        buf.writeBytes(data);
    }

    public static CGameUpdatePacket decode(ByteBuf buf) {
        RoomCoords coords = RoomCoords.read(buf);
        String id = readString(buf);

        ClientGamePacket packet = GamePacketRegistry.createClientPacket(id);
        if (packet != null) {
            int length = buf.readInt();
            ByteBuf data = buf.readBytes(length);
            packet.fromBytes(data);
            return new CGameUpdatePacket(coords, packet);
        }
        return null; // Should probably handle unknown packet ID gracefully
    }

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
