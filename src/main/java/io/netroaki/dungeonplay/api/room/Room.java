package io.netroaki.dungeonplay.api.room;

/**
 * Represents a game room
 */
public class Room {
    private final String id;
    private final RoomCoords coords;
    private final net.minecraft.world.level.levelgen.structure.BoundingBox boundingBox;

    public Room(String id, RoomCoords coords, net.minecraft.world.level.levelgen.structure.BoundingBox boundingBox) {
        this.id = id;
        this.coords = coords;
        this.boundingBox = boundingBox;
    }

    public String getId() {
        return id;
    }

    public RoomCoords getCoords() {
        return coords;
    }

    public net.minecraft.world.level.levelgen.structure.BoundingBox getBoundingBox() {
        return boundingBox;
    }
}
