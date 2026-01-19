package io.netroaki.dungeonplay.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.netroaki.dungeonplay.lightsout.LightsOutGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class GenerateLightsOutCommand {

        public static void register(Object dispatcherObj) {
                if (dispatcherObj instanceof CommandDispatcher) {
                        @SuppressWarnings("unchecked")
                        CommandDispatcher<CommandSourceStack> dispatcher = (CommandDispatcher<CommandSourceStack>) dispatcherObj;

                        dispatcher.register(Commands.literal("dungeonplay")
                                        .then(Commands.literal("lightsout")
                                                        .executes(ctx -> generate(ctx, 5, 5))
                                                        .then(Commands
                                                                        .argument("width",
                                                                                        com.mojang.brigadier.arguments.IntegerArgumentType
                                                                                                        .integer(3, 15))
                                                                        .then(Commands
                                                                                        .argument("height",
                                                                                                        com.mojang.brigadier.arguments.IntegerArgumentType
                                                                                                                        .integer(3, 15))
                                                                                        .executes(ctx -> generate(ctx,
                                                                                                        com.mojang.brigadier.arguments.IntegerArgumentType
                                                                                                                        .getInteger(ctx,
                                                                                                                                        "width"),
                                                                                                        com.mojang.brigadier.arguments.IntegerArgumentType
                                                                                                                        .getInteger(ctx,
                                                                                                                                        "height")))))));
                }
        }

        private static int generate(CommandContext<CommandSourceStack> context, int width, int height) {
                try {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        BlockPos pos = player.blockPosition();

                        String gameId = "lightsout_" + System.currentTimeMillis();
                        RoomCoords coords = RoomCoords.ofChunk(pos.getX() >> 4, pos.getZ() >> 4);

                        // Center room on player
                        int startX = pos.getX() - (width / 2);
                        int startZ = pos.getZ() - (height / 2);

                        Room room = new Room(gameId, coords, new BoundingBox(
                                        startX - 1, pos.getY() - 1, startZ - 1,
                                        startX + width, pos.getY() + 1, startZ + height));

                        context.getSource().sendSuccess(
                                        () -> Component.literal("Generating Lights Out board at " + pos), false);

                        // 1. Generate Blocks
                        io.netroaki.dungeonplay.util.StructureGenerator.generateLootGamesRoom(player.serverLevel(), pos,
                                        width + 2, height + 2);
                        LightsOutGame.generateBoard(player.serverLevel(), pos, width, height);

                        // 2. Create and Register Game
                        LightsOutGame game = new LightsOutGame(gameId, room, null, player.serverLevel());
                        io.netroaki.dungeonplay.api.room.RoomAccess.registerGame(coords, game, room);

                        return 1;
                } catch (Exception e) {
                        context.getSource().sendFailure(Component.literal("Error: " + e.getMessage()));
                        e.printStackTrace();
                        return 0;
                }
        }
}
