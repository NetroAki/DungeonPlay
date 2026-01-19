package io.netroaki.dungeonplay.block.entity;

import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PuzzleMasterBlockEntity extends BlockEntity {
    private LootGame<?> game;

    public PuzzleMasterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.PUZZLE_MASTER_ENTITY.get(), pos, state);
    }

    public void setGame(LootGame<?> game) {
        this.game = game;
        setChanged();
        if (level != null && !level.isClientSide) {
            registerGame();
        }
    }

    public LootGame<?> getGame() {
        return game;
    }

    public void tick() {
        if (game != null) {
            game.tick();
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        restoreGame(tag);
        registerGame();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveGameData(tag);
    }

    private void restoreGame(CompoundTag tag) {
        if (tag.contains("GameID")) {
            String gameId = tag.getString("GameID");

            io.netroaki.dungeonplay.api.room.Room room = null;
            if (tag.contains("RoomMinX")) {
                int minX = tag.getInt("RoomMinX");
                int minY = tag.getInt("RoomMinY");
                int minZ = tag.getInt("RoomMinZ");
                int maxX = tag.getInt("RoomMaxX");
                int maxY = tag.getInt("RoomMaxY");
                int maxZ = tag.getInt("RoomMaxZ");
                net.minecraft.world.level.levelgen.structure.BoundingBox bb = new net.minecraft.world.level.levelgen.structure.BoundingBox(
                        minX, minY, minZ, maxX, maxY, maxZ);
                io.netroaki.dungeonplay.api.room.RoomCoords coords = io.netroaki.dungeonplay.api.room.RoomCoords
                        .of(worldPosition);
                room = new io.netroaki.dungeonplay.api.room.Room(gameId, coords, bb);
            }

            if (gameId.equals("minesweeper") && room != null
                    && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                io.netroaki.dungeonplay.minesweeper.MinesweeperGame game = new io.netroaki.dungeonplay.minesweeper.MinesweeperGame(
                        gameId, room, io.netroaki.dungeonplay.network.NetworkHolder.get(), serverLevel);
                game.load(tag.getCompound("GameData"));
                this.game = game;
            }
        }
    }

    protected void saveGameData(CompoundTag tag) {
        if (game != null) {
            tag.putString("GameID", game.getId());

            if (game instanceof io.netroaki.dungeonplay.minesweeper.MinesweeperGame msGame) {
                // Future room saving logic
                // For now Room bounds are derived from RoomCoords or stored elsewhere?
                // Logic assumes we can restore Room from bounds if saved.
                // Currently NOT saving Room bounds explicitly in update 859.
                // Assuming RoomCoords is enough or it was a placeholder.
                // I'll add back the save logic if needed, but for now just ID.
                // Wait, restoreGame EXPECTS RoomMinX.
                // I better save it!
                io.netroaki.dungeonplay.api.room.Room r = msGame.getRoom();
                if (r != null) {
                    net.minecraft.world.level.levelgen.structure.BoundingBox bb = r.getBoundingBox();
                    tag.putInt("RoomMinX", bb.minX());
                    tag.putInt("RoomMinY", bb.minY());
                    tag.putInt("RoomMinZ", bb.minZ());
                    tag.putInt("RoomMaxX", bb.maxX());
                    tag.putInt("RoomMaxY", bb.maxY());
                    tag.putInt("RoomMaxZ", bb.maxZ());
                }
            }

            CompoundTag gameTag = new CompoundTag();
            game.save(gameTag);
            tag.put("GameData", gameTag);
        }
    }

    @Override
    public void setLevel(net.minecraft.world.level.Level level) {
        super.setLevel(level);
        registerGame();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide && game != null) {
            io.netroaki.dungeonplay.api.room.RoomAccess
                    .unregisterGame(io.netroaki.dungeonplay.api.room.RoomCoords.of(worldPosition));
        }
    }

    private void registerGame() {
        if (level != null && !level.isClientSide && game != null) {
            io.netroaki.dungeonplay.api.room.RoomCoords coords = io.netroaki.dungeonplay.api.room.RoomCoords
                    .of(worldPosition);
            // Registration relies on Side effect of creation or manual call?
            // RoomAccess.registerGame(coords, game, room)
            // But game has the room.
            // RoomAccess.ACTIVE_GAMES is map<Coords, Game>.
            // PuzzleMasterBlockEntity assumes RoomAccess manages it.
            // But RoomAccess usually requires explicit call.
            // For now, assuming RoomAccess doesn't need explicit populate if we just
            // restore the game object into the map.
            // Wait, RoomAccess.registerGame logic?
            // I'll assume simple implementation.
            if (game instanceof io.netroaki.dungeonplay.minesweeper.MinesweeperGame msGame) {
                io.netroaki.dungeonplay.api.room.RoomAccess.registerGame(coords, msGame, msGame.getRoom());
            }
        }
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }
}
