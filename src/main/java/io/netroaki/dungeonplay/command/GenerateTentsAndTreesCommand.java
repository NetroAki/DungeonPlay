package io.netroaki.dungeonplay.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netroaki.dungeonplay.tentsandtrees.TentsAndTreesGame;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class GenerateTentsAndTreesCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dungeonplay")
                .then(Commands.literal("tentsandtrees")
                        .executes(context -> generate(context, 9, 9)) // Default 9x9 (7x7 grid)
                        .then(Commands.argument("width", IntegerArgumentType.integer(5, 20))
                                .then(Commands.argument("height", IntegerArgumentType.integer(5, 20))
                                        .executes(context -> generate(context,
                                                IntegerArgumentType.getInteger(context, "width"),
                                                IntegerArgumentType.getInteger(context, "height")))))));
    }

    private static int generate(CommandContext<CommandSourceStack> context, int width, int height) {
        try {
            CommandSourceStack source = context.getSource();
            ServerPlayer player = source.getPlayerOrException();
            BlockPos pos = player.blockPosition();

            int radX = width / 2;
            int radZ = height / 2;

            String id = "tentsandtrees_" + System.currentTimeMillis();
            RoomCoords coords = RoomCoords.ofChunk(pos.getX() >> 4, pos.getZ() >> 4);

            BoundingBox box = new BoundingBox(
                    pos.getX() - radX, pos.getY() - 1, pos.getZ() - radZ,
                    pos.getX() - radX + width - 1, pos.getY() + 10, pos.getZ() - radZ + height - 1);

            Room room = new Room(id, coords, box);

            // Create Game
            TentsAndTreesGame game = new TentsAndTreesGame(id, room, null, player.serverLevel());

            // Register Game
            RoomAccess.registerGame(coords, game, room);

            // Generate Physical Board
            io.netroaki.dungeonplay.util.StructureGenerator.generateLootGamesRoom(player.serverLevel(), pos, width + 2,
                    height + 2);
            TentsAndTreesGame.generateBoard(player.serverLevel(), pos, width, height);

            source.sendSuccess(() -> Component.literal("Generated Tents & Trees (" + width + "x" + height + ")"), true);

            // Init Game Logic
            game.initializeGame();

            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
