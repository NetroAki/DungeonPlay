package io.netroaki.dungeonplay.init;

import io.netroaki.dungeonplay.SimpleDungeonPlay;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

public class ModLootTables {
    public static final ResourceKey<LootTable> MINESWEEPER_REWARD = register("game/minesweeper_reward");

    private static ResourceKey<LootTable> register(String name) {
        // 1.21 uses ResourceLocation.tryBuild/parse and Registries.LOOT_TABLE
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.tryBuild(SimpleDungeonPlay.MOD_ID, name));
    }

    public static void register() {
    }
}
