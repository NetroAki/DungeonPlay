package io.netroaki.dungeonplay.api.packet;

import java.util.HashMap;
import java.util.Map;

public class GamePacketRegistry {
    private static final Map<String, Class<? extends ClientGamePacket>> clientPackets = new HashMap<>();
    private static final Map<String, Class<? extends ServerGamePacket>> serverPackets = new HashMap<>();

    public static void registerClientPacket(String id, Class<? extends ClientGamePacket> clazz) {
        clientPackets.put(id, clazz);
    }

    public static void registerServerPacket(String id, Class<? extends ServerGamePacket> clazz) {
        serverPackets.put(id, clazz);
    }

    public static Class<? extends ClientGamePacket> getClientPacketClass(String id) {
        return clientPackets.get(id);
    }

    public static Class<? extends ServerGamePacket> getServerPacketClass(String id) {
        return serverPackets.get(id);
    }

    public static ClientGamePacket createClientPacket(String id) {
        Class<? extends ClientGamePacket> clazz = clientPackets.get(id);
        if (clazz == null)
            return null;
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static ServerGamePacket createServerPacket(String id) {
        Class<? extends ServerGamePacket> clazz = serverPackets.get(id);
        if (clazz == null)
            return null;
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
