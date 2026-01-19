package io.netroaki.dungeonplay.init;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.netroaki.dungeonplay.DungeonPlay;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class ModItems {
        public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(DungeonPlay.MOD_ID, Registries.ITEM);

        public static final RegistrySupplier<Item> DUNGEON_WALL = ITEMS.register("dungeon_wall",
                        () -> new BlockItem(ModBlocks.DUNGEON_WALL.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> DUNGEON_CEILING = ITEMS.register("dungeon_ceiling",
                        () -> new BlockItem(ModBlocks.DUNGEON_CEILING.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> DUNGEON_FLOOR = ITEMS.register("dungeon_floor",
                        () -> new BlockItem(ModBlocks.DUNGEON_FLOOR.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> DUNGEON_DOOR = ITEMS.register("dungeon_door",
                        () -> new BlockItem(ModBlocks.DUNGEON_DOOR.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> DUNGEON_SMART_FLOOR = ITEMS.register("dungeon_smart_floor",
                        () -> new BlockItem(ModBlocks.DUNGEON_SMART_FLOOR.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> PUZZLE_MASTER = ITEMS.register("puzzle_master",
                        () -> new BlockItem(ModBlocks.PUZZLE_MASTER.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> DUNGEON_LAMP = ITEMS.register("dungeon_lamp",
                        () -> new BlockItem(ModBlocks.DUNGEON_LAMP.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> CRACKED_DUNGEON_WALL = ITEMS.register("cracked_dungeon_wall",
                        () -> new BlockItem(ModBlocks.CRACKED_DUNGEON_WALL.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> CRACKED_DUNGEON_CEILING = ITEMS.register("cracked_dungeon_ceiling",
                        () -> new BlockItem(ModBlocks.CRACKED_DUNGEON_CEILING.get(),
                                        new Item.Properties()));

        public static final RegistrySupplier<Item> CRACKED_DUNGEON_FLOOR = ITEMS.register("cracked_dungeon_floor",
                        () -> new BlockItem(ModBlocks.CRACKED_DUNGEON_FLOOR.get(),
                                        new Item.Properties()));

        public static void register() {
                ITEMS.register();
        }
}
