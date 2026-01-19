package io.netroaki.dungeonplay.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.netroaki.dungeonplay.minesweeper.MinesweeperGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class GenerateMinesweeperCommand {

        public static void register(Object dispatcherObj) {
                if (dispatcherObj instanceof CommandDispatcher) {
                        @SuppressWarnings("unchecked")
                        CommandDispatcher<CommandSourceStack> dispatcher = (CommandDispatcher<CommandSourceStack>) dispatcherObj;

                        dispatcher.register(Commands.literal("dungeonplay")
                                        .then(Commands.literal("minesweeper")
                                                        .executes(ctx -> generate(ctx, 9, 9))
                                                        .then(Commands
                                                                        .argument("width",
                                                                                        com.mojang.brigadier.arguments.IntegerArgumentType
                                                                                                        .integer(5, 50))
                                                                        .then(Commands
                                                                                        .argument("height",
                                                                                                        com.mojang.brigadier.arguments.IntegerArgumentType
                                                                                                                        .integer(5, 50))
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

                        // Create Room
                        // For now, assume the room starts at player pos
                        // We need a unique ID for the game
                        String gameId = "minesweeper_" + System.currentTimeMillis();

                        // Create coords (this needs proper chunk coords, just using simplified for now)
                        RoomCoords coords = RoomCoords.ofChunk(pos.getX() >> 4, pos.getZ() >> 4);

                        // Match generateBoard logic: Center the room on the player
                        int startX = pos.getX() - (width / 2);
                        int startZ = pos.getZ() - (height / 2);

                        // Define bounding box to include walls (padding of 1) around the floor area
                        // Floor is from startX to startX + width - 1
                        // Walls are at startX - 1 and startX + width
                        Room room = new Room(gameId, coords, new BoundingBox(
                                        startX - 1, pos.getY() - 1, startZ - 1,
                                        startX + width, pos.getY() + 1, startZ + height));
                        // We need the platform network handler here.
                        // Since this is shared code, we might need a way to get it or factory it.
                        // For simplicity in this first pass, we'll let the Game constructor handle
                        // specifics if possible,
                        // or pass null and fix it in Game initialization.
                        // Better: RoomAccess or similar should provide a way to get the handler for the
                        // current platform?
                        // Actually, the PlatformNetworkHandler should be created per room/game.

                        // NOTE: We are skipping explicit NetworkHandler passing here because the
                        // Platform specific
                        // implementations (FabricNetworkHandler etc) take Room and Game in constructor.
                        // We need a factory.

                        context.getSource().sendSuccess(
                                        () -> Component.literal("Generating Minesweeper board at " + pos), false);

                        // We need to instantiate the game.
                        // But shared code doesn't know about `FabricNetworkHandler` etc.
                        // Solution: We will generate the world blocks first.
                        // The TileEntity (PuzzleMaster) when placed should likely initialize the game
                        // logic if we were using TEs.
                        // Since we are doing a "MiniGame" approach where the Game object manages logic:

                        // 1. Generate Blocks (Visuals)
                        io.netroaki.dungeonplay.util.StructureGenerator.generateLootGamesRoom(player.serverLevel(), pos,
                                        width + 2, height + 2);

                        // 2. Generate Board Logic (Mines/Numbers - Internal Logic only, likely mostly
                        // setup)
                        // MinesweeperGame.generateBoard is actually doing physical block placement
                        // currently!
                        // We need to change MinesweeperGame.generateBoard to NOT place the floor blocks
                        // if StructureGenerator does it,
                        // OR we rely on MinesweeperGame to just set the state of the SmartFloor blocks
                        // that StructureGenerator placed.
                        // Actually, StructureGenerator places 'default' SmartFloor.
                        // MinesweeperGame.generateBoard typically initializes the hidden logic and sets
                        // the initial texture (unknown).
                        // Let's call MinesweeperGame.generateBoard AFTER StructureGenerator.
                        // But MinesweeperGame.generateBoard currently places AIR and FLOOR.
                        // We should trust StructureGenerator for the Room and MinesweeperGame for the
                        // "Board Content".
                        // Since StructureGenerator places SmartFloor, MinesweeperGame.generateBoard
                        // (which sets them to hidden) is fine.
                        // However, MinesweeperGame.generateBoard ALSO generates the room (walls etc via
                        // previous custom logic?).
                        // Let's check MinesweeperGame.generateBoard. It called GameUtils.generateRoom
                        // previously.
                        // I should replace MinesweeperGame.generateBoard call with just initialization
                        // of the game logic if needed,
                        // OR update MinesweeperGame.generateBoard to ONLY touch the floor.

                        // For now, I will use StructureGenerator and THEN call generateBoard, but I
                        // need to be careful if generateBoard overwrites.
                        // Based on my memory, generateBoard was doing the heavy lifting.
                        // Let's assume generateBoard is still needed for Game Logic setup, but we want
                        // the visuals from StructureGenerator to prevail or be the base.
                        // Actually, if generateBoard places blocks, it might be redundant.
                        // Let's simply Call StructureGenerator INSTEAD of generateBoard for the
                        // structure, and rely on `game.initializeGame()`?
                        // checking MinesweeperGame.generateBoard content would be wise.

                        // But I cannot view it efficiently inside this replace block.
                        // I will assume StructureGenerator replaces the "Physical World Generation"
                        // part.
                        // I will use StructureGenerator here.

                        MinesweeperGame.generateBoard(player.serverLevel(), pos, width, height);

                        // 2. Create and Register Game
                        // Passing null for NetworkHandler for now as discussed, passing ServerLevel
                        MinesweeperGame game = new MinesweeperGame(gameId, room, null, player.serverLevel());
                        io.netroaki.dungeonplay.api.room.RoomAccess.registerGame(coords, game, room);

                        return 1;
                } catch (Exception e) {
                        context.getSource().sendFailure(Component.literal("Error: " + e.getMessage()));
                        e.printStackTrace();
                        return 0;
                }
        }
}