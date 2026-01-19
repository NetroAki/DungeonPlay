package io.netroaki.dungeonplay.util;

import io.netroaki.dungeonplay.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class StructureGenerator {

    /**
     * Generates a standard LootGames room.
     * Dimensions: 21x21 floor.
     * Walls: 3 blocks high (surrounding air).
     * Ceiling: Above the 3-block high air space.
     * Total Height: 5 blocks (Floor + 3 Air + Ceiling).
     * 
     * @param level  The level to generate in.
     * @param center The center position of the floor (Puzzle Master location).
     */
    public static void generateLootGamesRoom(ServerLevel level, BlockPos center, int widthInput, int heightInput) {
        int radiusX = widthInput / 2;
        int radiusZ = heightInput / 2;
        int floorY = center.getY();

        // Floor and Ceiling variants
        BlockState floor = ModBlocks.DUNGEON_FLOOR.get().defaultBlockState();
        BlockState crackedFloor = ModBlocks.CRACKED_DUNGEON_FLOOR.get().defaultBlockState();

        BlockState wall = ModBlocks.DUNGEON_WALL.get().defaultBlockState();
        BlockState crackedWall = ModBlocks.CRACKED_DUNGEON_WALL.get().defaultBlockState();

        BlockState ceiling = ModBlocks.DUNGEON_CEILING.get().defaultBlockState();
        BlockState crackedCeiling = ModBlocks.CRACKED_DUNGEON_CEILING.get().defaultBlockState();

        BlockState lamp = ModBlocks.DUNGEON_LAMP.get().defaultBlockState();
        BlockState smartFloor = ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState();

        for (int x = -radiusX; x <= radiusX; x++) {
            for (int z = -radiusZ; z <= radiusZ; z++) {
                BlockPos floorPos = center.offset(x, 0, z);

                boolean isEdge = (x == -radiusX || x == radiusX || z == -radiusZ || z == radiusZ);

                // 1. Generate Floor
                if (isEdge) {
                    // Border floor is regular dungeon floor
                    level.setBlock(floorPos, level.random.nextFloat() < 0.2f ? crackedFloor : floor, 3);
                } else {
                    // Inner floor is Smart Floor (19x19 area)
                    level.setBlock(floorPos, smartFloor, 3);
                }

                // 2. Generate Ceiling (Y+4)
                BlockPos ceilingPos = floorPos.above(4);
                level.setBlock(ceilingPos, level.random.nextFloat() < 0.2f ? crackedCeiling : ceiling, 3);

                // 3. Generate Walls (Y+1 to Y+3) or Clear Air
                for (int y = 1; y <= 3; y++) {
                    BlockPos pos = floorPos.above(y);
                    if (isEdge) {
                        // Wall
                        if (y == 2) {
                            // Midpoint of wall (1, 2, 3 -> 2 is mid)
                            // Wiki: "A ring of Dungeon Lamps is placed at the midpoint"
                            level.setBlock(pos, lamp, 3);
                        } else {
                            level.setBlock(pos, level.random.nextFloat() < 0.2f ? crackedWall : wall, 3);
                        }
                    } else {
                        // Air
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        // Place Puzzle Master at Center
        level.setBlock(center, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);
    }
}
