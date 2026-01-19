package io.netroaki.dungeonplay.init;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.netroaki.dungeonplay.DungeonPlay;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {
        public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(DungeonPlay.MOD_ID,
                        Registries.BLOCK);

        public static final RegistrySupplier<Block> DUNGEON_WALL = BLOCKS.register("dungeon_wall",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F)));

        public static final RegistrySupplier<Block> DUNGEON_CEILING = BLOCKS.register("dungeon_ceiling",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F)));

        public static final RegistrySupplier<Block> DUNGEON_FLOOR = BLOCKS.register("dungeon_floor",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F)));

        public static final RegistrySupplier<Block> DUNGEON_DOOR = BLOCKS.register("dungeon_door",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F))); // Placeholder,
                                                                                                                        // should
                                                                                                                        // be
                                                                                                                        // DoorBlock
                                                                                                                        // likely?

        // Custom blocks will be replaced with their specific classes in next steps if
        // needed
        public static final RegistrySupplier<Block> DUNGEON_SMART_FLOOR = BLOCKS.register("dungeon_smart_floor",
                        () -> new io.netroaki.dungeonplay.block.SmartFloorBlock(
                                        BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F)));

        public static final RegistrySupplier<Block> DUNGEON_LAMP = BLOCKS.register("dungeon_lamp",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F)
                                        .lightLevel(state -> 15)));

        public static final RegistrySupplier<Block> CRACKED_DUNGEON_WALL = BLOCKS.register("cracked_dungeon_wall",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F)));

        public static final RegistrySupplier<Block> CRACKED_DUNGEON_CEILING = BLOCKS.register("cracked_dungeon_ceiling",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F)));

        public static final RegistrySupplier<Block> CRACKED_DUNGEON_FLOOR = BLOCKS.register("cracked_dungeon_floor",
                        () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6.0F)));

        public static final RegistrySupplier<Block> PUZZLE_MASTER = BLOCKS.register("puzzle_master",
                        () -> new io.netroaki.dungeonplay.block.PuzzleMasterBlock(
                                        BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.0F, 6.0F)));

        public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister
                        .create(DungeonPlay.MOD_ID, Registries.BLOCK_ENTITY_TYPE);

        public static final RegistrySupplier<net.minecraft.world.level.block.entity.BlockEntityType<io.netroaki.dungeonplay.block.entity.PuzzleMasterBlockEntity>> PUZZLE_MASTER_ENTITY = BLOCK_ENTITIES
                        .register("puzzle_master",
                                        () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(
                                                        io.netroaki.dungeonplay.block.entity.PuzzleMasterBlockEntity::new,
                                                        PUZZLE_MASTER.get()).build(null));

        public static void register() {
                BLOCKS.register();
                BLOCK_ENTITIES.register();
        }
}
