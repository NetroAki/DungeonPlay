package io.netroaki.dungeonplay.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netroaki.dungeonplay.mastermind.MastermindGame;
import io.netroaki.dungeonplay.util.StructureGenerator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class GenerateMastermindCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dungeonplay")
                .then(Commands.literal("mastermind")
                        .executes(GenerateMastermindCommand::execute)));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        BlockPos center = BlockPos.containing(source.getPosition());

        // Fixed size for Mastermind: 8x10 board + walls
        int width = 11;
        int length = 13;

        // 1. Generate Structure
        StructureGenerator.generateLootGamesRoom(level, center, width, length);

        // 2. Generate Board
        MastermindGame.generateBoard(level, center.above()); // No args for size, it's fixed

        // 3. Register Game
        int radiusX = width / 2;
        int radiusZ = length / 2;
        int minX = center.getX() - radiusX;
        int minZ = center.getZ() - radiusZ;
        int minY = center.getY();

        BoundingBox bb = new BoundingBox(minX, minY, minZ, minX + width, minY + 6, minZ + length);
        RoomCoords coords = RoomCoords.of(center.above()); // PuzzleMaster is at center.above()
        Room room = new Room("mastermind", coords, bb);

        MastermindGame game = new MastermindGame("mastermind", room, null, level);
        RoomAccess.registerGame(coords, game, room);

        return 1;
    }
}
