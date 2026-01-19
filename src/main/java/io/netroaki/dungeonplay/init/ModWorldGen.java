package io.netroaki.dungeonplay.init;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.netroaki.dungeonplay.SimpleDungeonPlay;
import io.netroaki.dungeonplay.worldgen.DungeonFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ModWorldGen {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(SimpleDungeonPlay.MOD_ID,
            Registries.FEATURE);

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> DUNGEON_FEATURE = FEATURES.register(
            "dungeon_feature",
            () -> new DungeonFeature(NoneFeatureConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }
}
