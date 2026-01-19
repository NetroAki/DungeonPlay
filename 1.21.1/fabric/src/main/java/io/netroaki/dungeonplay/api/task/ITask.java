package io.netroaki.dungeonplay.api.task;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

/**
 * Represents a deferred task that can be executed at a later time.
 */
public interface ITask {
    /**
     * Get the name of this task class for serialization
     */
    default String getName() {
        return getClass().getName();
    }

    /**
     * Execute this task
     * @param level The level/world context
     */
    void execute(Level level);

    /**
     * Serialize this task for saving/syncing
     */
    CompoundTag serialize();

    /**
     * Deserialize this task from serialized data
     */
    void deserialize(CompoundTag tag);
}