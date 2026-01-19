package io.netroaki.dungeonplay.init;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.netroaki.dungeonplay.DungeonPlay;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(DungeonPlay.MOD_ID,
            Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> DUNGEON_PLAY_TAB = TABS.register("dungeon_play_tab",
            () -> CreativeTabRegistry.create(builder -> {
                builder.title(Component.translatable("itemGroup.dungeonplay.tab"));
                builder.icon(() -> new ItemStack(ModItems.PUZZLE_MASTER.get()));
                builder.displayItems((parameters, output) -> {
                    output.accept(ModItems.DUNGEON_WALL.get());
                    output.accept(ModItems.DUNGEON_CEILING.get());
                    output.accept(ModItems.DUNGEON_FLOOR.get());
                    output.accept(ModItems.DUNGEON_DOOR.get());
                    output.accept(ModItems.DUNGEON_SMART_FLOOR.get());
                    output.accept(ModItems.PUZZLE_MASTER.get());
                    output.accept(ModItems.DUNGEON_LAMP.get());
                    output.accept(ModItems.CRACKED_DUNGEON_WALL.get());
                    output.accept(ModItems.CRACKED_DUNGEON_CEILING.get());
                    output.accept(ModItems.CRACKED_DUNGEON_FLOOR.get());
                });
            }));

    public static void register() {
        TABS.register();
    }
}
