package io.netroaki.dungeonplay.event;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.InteractionEvent;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.api.room.RoomCoords;
import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.minesweeper.MinesweeperGame;
import io.netroaki.dungeonplay.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;

public class ModEvents {
    public static void register() {
        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> {
            if (player.level().isClientSide) {
                return EventResult.pass();
            }

            // Check if block is our Smart Floor
            if (player.level().getBlockState(pos).is(ModBlocks.DUNGEON_SMART_FLOOR.get())) {
                RoomCoords coords = RoomCoords.ofChunk(pos.getX() >> 4, pos.getZ() >> 4);
                LootGame<?> game = RoomAccess.getGame(coords, player.level());

                if (game instanceof MinesweeperGame) {
                    MinesweeperGame msGame = (MinesweeperGame) game;
                    io.netroaki.dungeonplay.api.room.Room room = msGame.getRoom();
                    if (room != null) {
                        net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();
                        int startX = bb.minX() + 1;
                        int startZ = bb.minZ() + 1;

                        int relX = pos.getX() - startX;
                        int relZ = pos.getZ() - startZ;

                        if (player.isShiftKeyDown()) {
                            msGame.toggleFlag(relX, relZ);
                            player.displayClientMessage(Component.literal("Toggled flag: " + relX + ", " + relZ), true);
                        } else {
                            msGame.revealCell(relX, relZ);
                            // player.displayClientMessage(Component.literal("Revealing cell: " + relX + ",
                            // " + relZ), true);
                        }
                        return EventResult.interruptTrue();
                    }
                } else if (game instanceof io.netroaki.dungeonplay.lightsout.LightsOutGame) {
                    io.netroaki.dungeonplay.lightsout.LightsOutGame loGame = (io.netroaki.dungeonplay.lightsout.LightsOutGame) game;
                    io.netroaki.dungeonplay.api.room.Room room = loGame.getRoom();
                    if (room != null) {
                        net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();
                        int startX = bb.minX() + 1;
                        int startZ = bb.minZ() + 1;
                        int relX = pos.getX() - startX;
                        int relZ = pos.getZ() - startZ;

                        loGame.click(relX, relZ);
                        return EventResult.interruptTrue();
                    }
                } else if (game instanceof io.netroaki.dungeonplay.tentsandtrees.TentsAndTreesGame) {
                    io.netroaki.dungeonplay.tentsandtrees.TentsAndTreesGame ttGame = (io.netroaki.dungeonplay.tentsandtrees.TentsAndTreesGame) game;
                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                        ttGame.click(serverPlayer, pos);
                        return EventResult.interruptTrue();
                    }
                } else if (game instanceof io.netroaki.dungeonplay.simon.SimonGame) {
                    io.netroaki.dungeonplay.simon.SimonGame simonGame = (io.netroaki.dungeonplay.simon.SimonGame) game;
                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                        simonGame.click(serverPlayer, pos);
                        return EventResult.interruptTrue();
                    }
                } else if (game instanceof io.netroaki.dungeonplay.whackamole.WhackAMoleGame) {
                    io.netroaki.dungeonplay.whackamole.WhackAMoleGame wmGame = (io.netroaki.dungeonplay.whackamole.WhackAMoleGame) game;
                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                        wmGame.click(serverPlayer, pos);
                        return EventResult.interruptTrue();
                    }
                } else if (game instanceof io.netroaki.dungeonplay.candycrush.CandyCrushGame) {
                    io.netroaki.dungeonplay.candycrush.CandyCrushGame ccGame = (io.netroaki.dungeonplay.candycrush.CandyCrushGame) game;
                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                        ccGame.click(serverPlayer, pos);
                        return EventResult.interruptTrue();
                    }
                } else if (game instanceof io.netroaki.dungeonplay.mastermind.MastermindGame) {
                    io.netroaki.dungeonplay.mastermind.MastermindGame mmGame = (io.netroaki.dungeonplay.mastermind.MastermindGame) game;
                    if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                        mmGame.click(serverPlayer, pos);
                        return EventResult.interruptTrue();
                    }
                }
            }

            return EventResult.pass();
        });
    }
}
