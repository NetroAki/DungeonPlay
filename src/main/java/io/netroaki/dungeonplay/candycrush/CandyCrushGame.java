package io.netroaki.dungeonplay.candycrush;

import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.init.ModBlocks;
import io.netroaki.dungeonplay.init.ModLootTables;
import io.netroaki.dungeonplay.block.SmartFloorBlock;
import io.netroaki.dungeonplay.util.GameUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;

public class CandyCrushGame extends LootGame<CandyCrushGame> {
    private final Room room;
    private final ServerLevel level;

    private int width;
    private int height;

    private int[][] board;
    private int score = 0;
    private int targetScore = 100;
    private boolean gameActive = false;

    private int selectedX = -1;
    private int selectedY = -1;

    private int cascadeTimer = 0;

    public CandyCrushGame(String id, Room room, Object networkHandler, ServerLevel level) {
        super(id);
        this.room = room;
        this.level = level;

        this.width = room.getBoundingBox().getXSpan() - 2;
        this.height = room.getBoundingBox().getZSpan() - 2;
        if (this.width > 8)
            this.width = 8;
        if (this.height > 8)
            this.height = 8;

        this.board = new int[width][height];
    }

    @Override
    public io.netroaki.dungeonplay.network.PlatformNetworkHandler getNetworkHandler() {
        return null;
    }

    @Override
    public void tick() {
        if (!gameActive)
            return;

        if (cascadeTimer > 0) {
            cascadeTimer--;
            if (cascadeTimer == 0) {
                applyGravity();
                fillEmpty();

                if (hasMatches()) {
                    removeMatches();
                    cascadeTimer = 10;
                } else {
                    selectedX = -1;
                    selectedY = -1;
                    updateBoard();
                }
            }
        }

        if (score >= targetScore) {
            win();
        }
    }

    public void startGame() {
        score = 0;
        gameActive = true;
        selectedX = -1;
        selectedY = -1;
        initializeBoard();
        updateBoard();
    }

    private void initializeBoard() {
        RandomSource rand = level.getRandom();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                board[x][y] = rand.nextInt(6);
            }
        }

        while (hasMatches()) {
            removeMatches();
            fillEmpty();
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

        if (selectedX == -1) {
            selectedX = x;
            selectedY = y;
            updateBoard();
            GameUtils.playClickSound(level, pos);
        } else {
            boolean adjacent = (Math.abs(selectedX - x) == 1 && selectedY == y) ||
                    (Math.abs(selectedY - y) == 1 && selectedX == x);

            if (adjacent) {
                swap(selectedX, selectedY, x, y);

                if (hasMatches()) {
                    GameUtils.playSound(level, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), 1.0f, 1.0f);
                    removeMatches();
                    cascadeTimer = 10;
                } else {
                    swap(selectedX, selectedY, x, y);
                    GameUtils.playClickSound(level, pos);
                }

                selectedX = -1;
                selectedY = -1;
                updateBoard();
            } else {
                selectedX = x;
                selectedY = y;
                updateBoard();
                GameUtils.playClickSound(level, pos);
            }
        }
    }

    private void swap(int x1, int y1, int x2, int y2) {
        int temp = board[x1][y1];
        board[x1][y1] = board[x2][y2];
        board[x2][y2] = temp;
    }

    private boolean hasMatches() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width - 2; x++) {
                if (board[x][y] == board[x + 1][y] && board[x][y] == board[x + 2][y]) {
                    return true;
                }
            }
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height - 2; y++) {
                if (board[x][y] == board[x][y + 1] && board[x][y] == board[x][y + 2]) {
                    return true;
                }
            }
        }

        return false;
    }

    private void removeMatches() {
        boolean[][] marked = new boolean[width][height];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width - 2; x++) {
                if (board[x][y] == board[x + 1][y] && board[x][y] == board[x + 2][y]) {
                    marked[x][y] = true;
                    marked[x + 1][y] = true;
                    marked[x + 2][y] = true;
                }
            }
        }

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height - 2; y++) {
                if (board[x][y] == board[x][y + 1] && board[x][y] == board[x][y + 2]) {
                    marked[x][y] = true;
                    marked[x][y + 1] = true;
                    marked[x][y + 2] = true;
                }
            }
        }

        int matchCount = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (marked[x][y]) {
                    board[x][y] = -1;
                    matchCount++;
                }
            }
        }

        score += matchCount * 10;
    }

    private void applyGravity() {
        for (int x = 0; x < width; x++) {
            for (int y = height - 1; y >= 0; y--) {
                if (board[x][y] == -1) {
                    for (int y2 = y - 1; y2 >= 0; y2--) {
                        if (board[x][y2] != -1) {
                            board[x][y] = board[x][y2];
                            board[x][y2] = -1;
                            break;
                        }
                    }
                }
            }
        }
    }

    private void fillEmpty() {
        RandomSource rand = level.getRandom();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (board[x][y] == -1) {
                    board[x][y] = rand.nextInt(6);
                }
            }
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
        resetBoard();
    }

    private void resetBoard() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                setBlock(x, y, 0);
            }
        }
    }

    private void updateBoard() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int candy = board[x][y];
                if (candy == -1)
                    continue;

                int state = 29 + candy;
                setBlock(x, y, state);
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

    public static void generateBoard(ServerLevel level, BlockPos centerPos, int width, int height) {
        level.setBlock(centerPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);

        int startX = centerPos.getX() - (width / 2);
        int startZ = centerPos.getZ() - (height / 2);
        int y = centerPos.getY() - 1;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < height; z++) {
                BlockPos floorPos = new BlockPos(startX + x, y, startZ + z);
                level.setBlock(floorPos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState()
                        .setValue(SmartFloorBlock.TEXTURE_STATE, 0), 3);
                level.setBlock(floorPos.above(), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        level.setBlock(centerPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putInt("Score", score);
        tag.putBoolean("Active", gameActive);
        tag.putInt("Width", width);
        tag.putInt("Height", height);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tag.putInt("board_" + x + "_" + y, board[x][y]);
            }
        }
    }

    @Override
    public void load(CompoundTag tag) {
        score = tag.getInt("Score");
        gameActive = tag.getBoolean("Active");
        width = tag.getInt("Width");
        height = tag.getInt("Height");

        board = new int[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                board[x][y] = tag.getInt("board_" + x + "_" + y);
            }
        }
    }
}
