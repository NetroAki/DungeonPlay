package io.netroaki.dungeonplay.worldgen;

import com.mojang.serialization.Codec;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.init.ModBlocks;
import io.netroaki.dungeonplay.minesweeper.MinesweeperGame;
import io.netroaki.dungeonplay.util.StructureGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class DungeonFeature extends Feature<NoneFeatureConfiguration> {

    public DungeonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        // Only generate in ServerLevel
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }

        // Randomly select room size
        int width = 7 + random.nextInt(10); // 7 to 16 inclusive
        int length = 7 + random.nextInt(10); // 7 to 16 inclusive
        int height = 6;

        // Generate the room shell
        // We use slightly offset center to ensure origin is within the room
        BlockPos center = origin.offset(width / 2, 0, length / 2);

        // Use existing structure generator to build walls & floor
        StructureGenerator.generateLootGamesRoom(serverLevel, center, width, length);

        // Define room bounds for registration
        int minX = center.getX() - (width / 2);
        int minZ = center.getZ() - (length / 2);
        int minY = center.getY();
        BoundingBox bb = new BoundingBox(minX, minY, minZ, minX + width, minY + height, minZ + length);

        // Register the room and game
        RoomCoords coords = RoomCoords.of(center.above()); // Puzzle Master position
        Room room = new Room("dungeon_gen_" + coords.hashCode(), coords, bb);

        // Randomly select a game
        int gameType = random.nextInt(7);

        LootGame<?> game;
        String roomName = "dungeon_gen_" + coords.hashCode();

        switch (gameType) {
            case 0 -> {
                // Minesweeper
                io.netroaki.dungeonplay.minesweeper.MinesweeperGame.generateBoard(serverLevel, center.above(), width,
                        length);
                game = new io.netroaki.dungeonplay.minesweeper.MinesweeperGame("minesweeper_" + coords.hashCode(), room,
                        null, serverLevel);
            }
            case 1 -> {
                // Lights Out
                io.netroaki.dungeonplay.lightsout.LightsOutGame.generateBoard(serverLevel, center.above(), width,
                        length);
                game = new io.netroaki.dungeonplay.lightsout.LightsOutGame("lightsout_" + coords.hashCode(), room, null,
                        serverLevel);
            }
            case 2 -> {
                // Tents & Trees
                // Needs fixed size 5x5 + padding = 7x7 min
                int size = Math.min(width, length);
                if (size < 7)
                    size = 7;
                io.netroaki.dungeonplay.tentsandtrees.TentsAndTreesGame.generateBoard(serverLevel, center.above(), size,
                        size);
                game = new io.netroaki.dungeonplay.tentsandtrees.TentsAndTreesGame("tentsandtrees_" + coords.hashCode(),
                        room, null, serverLevel);
            }
            case 3 -> {
                // Whack-a-Mole
                io.netroaki.dungeonplay.whackamole.WhackAMoleGame.generateBoard(serverLevel, center.above(), width,
                        length);
                game = new io.netroaki.dungeonplay.whackamole.WhackAMoleGame("whackamole_" + coords.hashCode(), room,
                        null, serverLevel);
            }
            case 4 -> {
                // Simon
                io.netroaki.dungeonplay.simon.SimonGame.generateBoard(serverLevel, center.above());
                game = new io.netroaki.dungeonplay.simon.SimonGame("simon_" + coords.hashCode(), room, null,
                        serverLevel);
            }
            case 5 -> {
                // Candy Crush
                io.netroaki.dungeonplay.candycrush.CandyCrushGame.generateBoard(serverLevel, center.above(), width,
                        length);
                game = new io.netroaki.dungeonplay.candycrush.CandyCrushGame("candycrush_" + coords.hashCode(), room,
                        null, serverLevel);
            }
            case 6 -> {
                // Mastermind
                io.netroaki.dungeonplay.mastermind.MastermindGame.generateBoard(serverLevel, center.above());
                game = new io.netroaki.dungeonplay.mastermind.MastermindGame("mastermind_" + coords.hashCode(), room,
                        null, serverLevel);
            }
            default -> {
                // Fallback to Minesweeper
                io.netroaki.dungeonplay.minesweeper.MinesweeperGame.generateBoard(serverLevel, center.above(), width,
                        length);
                game = new io.netroaki.dungeonplay.minesweeper.MinesweeperGame("minesweeper_" + coords.hashCode(), room,
                        null, serverLevel);
            }
        }

        // Register immediately
        RoomAccess.registerGame(coords, game, room);

        return true;
    }
}
