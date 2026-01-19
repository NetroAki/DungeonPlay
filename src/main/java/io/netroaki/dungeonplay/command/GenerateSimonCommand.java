package io.netroaki.dungeonplay.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netroaki.dungeonplay.simon.SimonGame;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class GenerateSimonCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dungeonplay")
                .then(Commands.literal("simon")
                        .executes(context -> generate(context, 21, 21)) // Fixed 21x21 usually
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

            // Default Simon roughly fits in standard room
            int startX = pos.getX() - (width / 2);
            int startZ = pos.getZ() - (height / 2);

            String id = "simon_" + System.currentTimeMillis();
            RoomCoords coords = RoomCoords.ofChunk(pos.getX() >> 4, pos.getZ() >> 4);

            BoundingBox box = new BoundingBox(
                    startX - 1, pos.getY() - 1, startZ - 1,
                    startX + width, pos.getY() + 1, startZ + height);

            Room room = new Room(id, coords, box);

            // Create Game
            SimonGame game = new SimonGame(id, room, null, player.serverLevel());

            // Register Game
            RoomAccess.registerGame(coords, game, room);

            // Generate Physical Board
            io.netroaki.dungeonplay.util.StructureGenerator.generateLootGamesRoom(player.serverLevel(), pos, width,
                    height);
            SimonGame.generateBoard(player.serverLevel(), pos);

            source.sendSuccess(() -> Component.literal("Generated Simon Game"), true);

            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
