package io.netroaki.dungeonplay.simonsays;

import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.network.PlatformNetworkHandler;

public class SimonSaysGame extends LootGame<SimonSaysGame> {
    private final Room room;
    private final PlatformNetworkHandler networkHandler;

    public SimonSaysGame(String id, Room room, PlatformNetworkHandler networkHandler) {
        super(id);
        this.room = room;
        this.networkHandler = networkHandler;
    }

    @Override
    public PlatformNetworkHandler getNetworkHandler() {
        return networkHandler;
    }

    @Override
    public void save(net.minecraft.nbt.CompoundTag tag) {
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
    }
}