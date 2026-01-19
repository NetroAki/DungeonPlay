package io.netroaki.dungeonplay.api.room;

import io.netroaki.dungeonplay.game.LootGame;
import net.minecraft.world.level.Level;
import java.util.HashMap;
import java.util.Map;

public class RoomAccess {
    private static final Map<RoomCoords, LootGame<?>> ACTIVE_GAMES = new HashMap<>();
    private static final Map<RoomCoords, Room> ACTIVE_ROOMS = new HashMap<>();

    public static void registerGame(RoomCoords coords, LootGame<?> game, Room room) {
        ACTIVE_GAMES.put(coords, game);
        ACTIVE_ROOMS.put(coords, room);
    }

    public static void unregisterGame(RoomCoords coords) {
        ACTIVE_GAMES.remove(coords);
        ACTIVE_ROOMS.remove(coords);
    }

    public static LootGame<?> getGame(RoomCoords coords, Level level) {
        // In a real implementation we would check the level/dimension too
        // For now, simple static map
        return ACTIVE_GAMES.get(coords);
    }

    public static Room getRoom(RoomCoords coords, Level level) {
        return ACTIVE_ROOMS.get(coords);
    }
}
