package io.netroaki.dungeonplay.init;

import io.netroaki.dungeonplay.SimpleDungeonPlay;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;

public class ModLootTables {
    public static final ResourceKey<LootTable> MINESWEEPER_REWARD = register("game/minesweeper_reward");

    private static ResourceKey<LootTable> register(String name) {
        // In 1.20.1, Registries.LOOT_TABLE exists. If not, we check for alternate name.
        // If compilation failed, maybe it's not Registries.LOOT_TABLE?
        // It's possible it is referencing the Registry object not the Key.
        // ResourceKey.create takes (ResourceKey<? extends Registry<T>> registryKey,
        // ResourceLocation location)
        // Registries.LOOT_TABLE is ResourceKey<Registry<LootTable>>.

        return ResourceKey.create(ResourceKey.createRegistryKey(new ResourceLocation("loot_table")), new ResourceLocation(SimpleDungeonPlay.MOD_ID, name));
    }

    public static void register() {
    }
}
