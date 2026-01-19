package io.netroaki.dungeonplay.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netroaki.dungeonplay.whackamole.WhackAMoleGame;
import io.netroaki.dungeonplay.util.StructureGenerator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class GenerateWhackAMoleCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dungeonplay")
                .then(Commands.literal("whackamole")
                        .then(Commands.argument("width", IntegerArgumentType.integer(5, 50))
                                .then(Commands.argument("height", IntegerArgumentType.integer(5, 50))
                                        .executes(GenerateWhackAMoleCommand::execute)))));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        int width = IntegerArgumentType.getInteger(context, "width");
        int height = IntegerArgumentType.getInteger(context, "height");
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        BlockPos center = BlockPos.containing(source.getPosition());

        // 1. Generate Structure
        StructureGenerator.generateLootGamesRoom(level, center, width, height);

        // 2. Generate Board
        WhackAMoleGame.generateBoard(level, center.above(), width, height);

        // 3. Register Game
        int radiusX = width / 2;
        int radiusZ = height / 2;
        int minX = center.getX() - radiusX;
        int minZ = center.getZ() - radiusZ;
        int minY = center.getY();

        BoundingBox bb = new BoundingBox(minX, minY, minZ, minX + width, minY + 6, minZ + height);
        RoomCoords coords = RoomCoords.of(center.above()); // PuzzleMaster is at center.above()
        Room room = new Room("whackamole", coords, bb);

        WhackAMoleGame game = new WhackAMoleGame("whackamole", room, null, level);
        RoomAccess.registerGame(coords, game, room);

        return 1;
    }
}
