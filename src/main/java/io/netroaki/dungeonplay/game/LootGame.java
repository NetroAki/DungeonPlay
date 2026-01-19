package io.netroaki.dungeonplay.game;

/**
 * Base class for all loot games
 */
public abstract class LootGame<T> {
    protected final String id;
    protected boolean gameActive;

    public LootGame(String id) {
        this.id = id;
        this.gameActive = true;
    }

    public String getId() {
        return id;
    }

    public boolean isGameActive() {
        return gameActive;
    }

    public abstract io.netroaki.dungeonplay.network.PlatformNetworkHandler getNetworkHandler();

    public abstract void save(net.minecraft.nbt.CompoundTag tag);

    public abstract void load(net.minecraft.nbt.CompoundTag tag);

    public void tick() {
    }
}
