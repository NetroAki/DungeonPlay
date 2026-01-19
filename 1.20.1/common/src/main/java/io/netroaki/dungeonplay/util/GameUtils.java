package io.netroaki.dungeonplay.util;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

public class GameUtils {
    public static void setLootTable(RandomizableContainerBlockEntity container, ResourceKey<LootTable> key, long seed) {
        container.setLootTable(key.location(), seed);
    }

    public static void playSound(Level level, BlockPos pos, SoundEvent event, float volume, float pitch) {
        level.playSound(null, pos, event, SoundSource.BLOCKS, volume, pitch);
    }

    public static void playClickSound(Level level, BlockPos pos) {
        playSound(level, pos, SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
    }

    public static void playExplodeSound(Level level, BlockPos pos) {
        playSound(level, pos, SoundEvents.GENERIC_EXPLODE, 1.0f, 1.0f);
    }

    public static void playNoteSound(Level level, BlockPos pos, float pitch) {
        playSound(level, pos, SoundEvents.NOTE_BLOCK_HARP.value(), 1.0f, pitch);
    }
}
