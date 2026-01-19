package io.netroaki.dungeonplay.whackamole;

import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.api.room.RoomAccess;
import io.netroaki.dungeonplay.network.PlatformNetworkHandler;
import io.netroaki.dungeonplay.init.ModBlocks;
import io.netroaki.dungeonplay.init.ModLootTables;
import io.netroaki.dungeonplay.block.SmartFloorBlock;
import io.netroaki.dungeonplay.util.GameUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.util.RandomSource;

public class WhackAMoleGame extends LootGame<WhackAMoleGame> {
    private final Room room;
    private final ServerLevel level;

    // States:
    // 26 = Hidden (Dirt)
    // 27 = Up (Mole)
    // 28 = Hit (Ouch)

    private int width;
    private int height;

    private int score = 0;
    private int levelNum = 1;
    private int timer = 0;
    private int spawnTimer = 0;

    private boolean gameActive = false;

    // Mole handling
    private int moleX = -1;
    private int moleY = -1;
    private int moleLife = 0;

    public WhackAMoleGame(String id, Room room, Object networkHandler, ServerLevel level) {
        super(id);
        this.room = room;
        this.level = level;

        this.width = room.getBoundingBox().getXSpan() - 2;
        this.height = room.getBoundingBox().getZSpan() - 2;
        if (this.width % 2 == 0)
            this.width--;
    }

    @Override
    public io.netroaki.dungeonplay.network.PlatformNetworkHandler getNetworkHandler() {
        return null;
    }

    @Override
    public void tick() {
        if (!gameActive)
            return;

        timer++;

        // Check level win
        if (score >= levelNum * 5) {
            levelNum++;
            GameUtils.playSound(level, getCenter(), SoundEvents.NOTE_BLOCK_CHIME.value(), 1.0f, 1.0f);
            if (levelNum > 4) {
                win();
                return;
            }
        }

        // Spawn mole logic
        if (moleX == -1) {
            spawnTimer--;
            if (spawnTimer <= 0) {
                spawnMole();
            }
        } else {
            moleLife--;
            if (moleLife <= 0) {
                // Mole escaped
                GameUtils.playClickSound(level, getBlockPos(moleX, moleY)); // Miss sound
                hideMole();
            }
        }
    }

    public void startGame() {
        score = 0;
        levelNum = 1;
        timer = 0;
        gameActive = true;
        resetBoard();
        spawnTimer = 20;
    }

    private void spawnMole() {
        RandomSource rand = level.getRandom();
        moleX = rand.nextInt(width);
        moleY = rand.nextInt(height);

        // Avoid center (PuzzleMaster) if odd size, but we offset coordinates so check
        // actual logic
        // Center is width/2, height/2
        if (moleX == width / 2 && moleY == height / 2) {
            // center is occupied by puzzle master usually, depending on generation.
            // Let's just pick another
            moleX = rand.nextInt(width);
        }

        moleLife = Math.max(10, 60 - (levelNum * 10)); // Faster each level

        setBlock(moleX, moleY, 27); // Up
        GameUtils.playNoteSound(level, getBlockPos(moleX, moleY), 1.0f);
    }

    private void hideMole() {
        if (moleX != -1) {
            setBlock(moleX, moleY, 26); // Hidden
            moleX = -1;
            moleY = -1;
            spawnTimer = Math.max(5, 30 - (levelNum * 5));
        }
    }

    public void click(ServerPlayer player, BlockPos pos) {
        if (!gameActive) {
            if (pos.equals(getCenter())) {
                startGame();
            }
            return;
        }

        int[] coords = getCoords(pos);
        if (coords == null)
            return;

        int x = coords[0];
        int y = coords[1];

        if (x == moleX && y == moleY) {
            // Hit!
            score++;
            GameUtils.playExplodeSound(level, pos); // Hit sound (using explode as impact)
            setBlock(x, y, 28); // Hit visual

            // Brief pause handled by tick next frame or just hide immediately?
            // Let's delay hide slightly for visual feedback?
            // For simplicity, hide immediately next tick or force state locally
            moleX = -1; // Mark invalid so tick doesn't count down life
            moleY = -1;

            // We need a way to show "Hit" state for a bit.
            // Let's use a "hitTimer" or just reset next spawn.
            spawnTimer = 10;
        }
    }

    private void win() {
        gameActive = false;
        BlockPos center = getCenter();
        level.setBlock(center, Blocks.CHEST.defaultBlockState(), 3);
        net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(center);
        if (be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container) {
            GameUtils.setLootTable(container, ModLootTables.MINESWEEPER_REWARD, level.getRandom().nextLong());
        }
        resetBoard(); // Clear moles
    }

    private void resetBoard() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                setBlock(x, y, 26); // All hidden
            }
        }
    }

    private void setBlock(int x, int y, int state) {
        BlockPos pos = getBlockPos(x, y);
        level.setBlock(pos,
                ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState().setValue(SmartFloorBlock.TEXTURE_STATE, state),
                3);
    }

    public BlockPos getCenter() {
        if (room != null) {
            net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();
            return new BlockPos(bb.minX() + 1 + width / 2, bb.minY() + 1, bb.minZ() + 1 + height / 2);
        }
        return BlockPos.ZERO;
    }

    private BlockPos getBlockPos(int x, int y) {
        if (room != null) {
            net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();
            return new BlockPos(bb.minX() + 1 + x, bb.minY() + 1, bb.minZ() + 1 + y);
        }
        return BlockPos.ZERO;
    }

    private int[] getCoords(BlockPos pos) {
        if (room != null) {
            net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();
            int x = pos.getX() - (bb.minX() + 1);
            int y = pos.getZ() - (bb.minZ() + 1);
            if (x >= 0 && x < width && y >= 0 && y < height) {
                return new int[] { x, y };
            }
        }
        return null;
    }

    public static void generateBoard(ServerLevel level, BlockPos itemPos, int width, int height) {
        // Center is the itemPos (where player is standing/looking)
        level.setBlock(itemPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);

        int startX = itemPos.getX() - (width / 2);
        int startZ = itemPos.getZ() - (height / 2);
        int y = itemPos.getY() - 1;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < height; z++) {
                BlockPos floorPos = new BlockPos(startX + x, y, startZ + z);
                level.setBlock(floorPos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState()
                        .setValue(SmartFloorBlock.TEXTURE_STATE, 26), 3); // 26 = Hidden
                level.setBlock(floorPos.above(), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        level.setBlock(itemPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putInt("Score", score);
        tag.putInt("Level", levelNum);
        tag.putBoolean("Active", gameActive);
    }

    @Override
    public void load(CompoundTag tag) {
        score = tag.getInt("Score");
        levelNum = tag.getInt("Level");
        gameActive = tag.getBoolean("Active");
    }
}