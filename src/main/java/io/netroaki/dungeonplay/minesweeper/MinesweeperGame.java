package io.netroaki.dungeonplay.minesweeper;

import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.network.PlatformNetworkHandler;
import io.netroaki.dungeonplay.init.ModBlocks;
import io.netroaki.dungeonplay.block.SmartFloorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.network.chat.Component;

/**
 * Minesweeper game implementation with networking support
 */
public class MinesweeperGame extends LootGame<MinesweeperGame> {
    private final Room room;
    private final PlatformNetworkHandler networkHandler;
    private final ServerLevel level;

    private boolean[][] minefield;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int[][] adjacentMines;
    private int width;
    private int height;

    private boolean generated = false;

    public MinesweeperGame(String id, Room room, PlatformNetworkHandler networkHandler, ServerLevel level) {
        super(id);
        this.room = room;
        this.networkHandler = networkHandler;
        this.level = level;
        // Calculate dimensions from room (remove walls padding)
        this.width = room.getBoundingBox().getXSpan() - 2;
        this.height = room.getBoundingBox().getZSpan() - 2;
        if (this.width % 2 == 0)
            this.width--;
        initializeGame();
        // Mines are now generated on first click
    }

    private void initializeGame() {
        minefield = new boolean[width][height];
        revealed = new boolean[width][height];
        flagged = new boolean[width][height];
        adjacentMines = new int[width][height];
        generated = false;
    }

    @Override
    public void save(net.minecraft.nbt.CompoundTag tag) {
        tag.putInt("Width", width);
        tag.putInt("Height", height);
        tag.putBoolean("Generated", generated);
        tag.putInt("FlagCount", flagCount);
        tag.putInt("TotalMines", totalMines);

        if (generated) {
            byte[] mines = new byte[width * height];
            byte[] revs = new byte[width * height];
            byte[] flags = new byte[width * height];

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int idx = x * height + y;
                    mines[idx] = (byte) (minefield[x][y] ? 1 : 0);
                    revs[idx] = (byte) (revealed[x][y] ? 1 : 0);
                    flags[idx] = (byte) (flagged[x][y] ? 1 : 0);
                }
            }
            tag.putByteArray("Mines", mines);
            tag.putByteArray("Revealed", revs);
            tag.putByteArray("Flagged", flags);
        }
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        width = tag.getInt("Width");
        height = tag.getInt("Height");
        generated = tag.getBoolean("Generated");
        flagCount = tag.getInt("FlagCount");
        totalMines = tag.getInt("TotalMines");

        initializeGame(); // Re-inits arrays

        if (generated) {
            byte[] mines = tag.getByteArray("Mines");
            byte[] revs = tag.getByteArray("Revealed");
            byte[] flags = tag.getByteArray("Flagged");

            if (mines.length == width * height) {
                for (int x = 0; x < width; x++) {
                    for (int y = 0; y < height; y++) {
                        int idx = x * height + y;
                        minefield[x][y] = mines[idx] == 1;
                        revealed[x][y] = revs[idx] == 1;
                        flagged[x][y] = flags[idx] == 1;
                    }
                }
            }
            calculateAdjacentMines();
        }
    }

    private void generateMines(int safeX, int safeY) {
        // Generate mines randomly, avoiding the safe zone (3x3 around click)
        int totalMines = (int) (width * height * 0.15); // 15% density
        int placed = 0;

        // Safety check to avoid infinite loops if board is too small
        if (width * height <= 9) {
            // Too small for safe zone, just skip exact spot
        }

        while (placed < totalMines) {
            int x = (int) (Math.random() * width);
            int y = (int) (Math.random() * height);

            // Check safe zone (3x3 around starting click)
            if (Math.abs(x - safeX) <= 1 && Math.abs(y - safeY) <= 1) {
                continue;
            }

            if (!minefield[x][y]) {
                minefield[x][y] = true;
                placed++;
            }
        }
        generated = true;
        calculateAdjacentMines();
    }

    private void calculateAdjacentMines() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (!minefield[x][y]) {
                    adjacentMines[x][y] = countAdjacentMines(x, y);
                }
            }
        }
    }

    private int countAdjacentMines(int x, int y) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    if (minefield[nx][ny]) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private int totalMines;
    private int flagCount;

    // ... (fields)

    // In initializeGame:
    // flagCount = 0; totalMines = 0;

    // In generateMines:
    // totalMines = (int) (width * height * 0.15);
    // ... placed++ ...

    public void revealCell(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return;
        }

        // CHORDING LOGIC
        if (revealed[x][y]) {
            int adjacent = adjacentMines[x][y];
            if (adjacent > 0) {
                int flags = countAdjacentFlags(x, y);
                if (flags == adjacent) {
                    // Chord!
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            if (dx == 0 && dy == 0)
                                continue;
                            int nx = x + dx;
                            int ny = y + dy;
                            if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                                if (!revealed[nx][ny] && !flagged[nx][ny]) {
                                    revealCell(nx, ny);
                                }
                            }
                        }
                    }
                }
            }
            return;
        }

        if (flagged[x][y]) {
            return;
        }

        // GEN FIRST MOVE LOGIC (already there, just ensure totalMines is set)
        if (!generated) {
            generateMines(x, y);
        }

        revealed[x][y] = true;
        updateBlockVisual(x, y);

        io.netroaki.dungeonplay.util.GameUtils.playClickSound(level, getBlockPos(x, y));

        if (minefield[x][y]) {
            onGameLost();
        } else if (adjacentMines[x][y] == 0) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    revealCell(x + dx, y + dy);
                }
            }
        }

        checkWinCondition();
        sendGameUpdate();
    }

    public void toggleFlag(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return;
        if (revealed[x][y])
            return;

        flagged[x][y] = !flagged[x][y];
        if (flagged[x][y])
            flagCount++;
        else
            flagCount--;

        updateBlockVisual(x, y);
        sendGameUpdate(); // Update HUD
    }

    private int countAdjacentFlags(int x, int y) {
        int count = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && nx < width && ny >= 0 && ny < height) {
                    if (flagged[nx][ny])
                        count++;
                }
            }
        }
        return count;
    }

    private void sendGameUpdate() {
        if (room != null && level != null && gameActive) {
            String msg = "Mines: " + flagCount + " / " + totalMines;
            net.minecraft.network.chat.Component component = net.minecraft.network.chat.Component.literal(msg);

            net.minecraft.world.phys.AABB bb = net.minecraft.world.phys.AABB.of(room.getBoundingBox()).inflate(10);

            for (net.minecraft.server.level.ServerPlayer player : level.players()) {
                if (bb.contains(player.position())) {
                    player.displayClientMessage(component, true);
                }
            }
        }
    }

    private BlockPos getBlockPos(int x, int y) {
        if (room != null) {
            net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();
            return new BlockPos(bb.minX() + 1 + x, bb.minY() + 1, bb.minZ() + 1 + y);
        }
        return BlockPos.ZERO;
    }

    private void updateBlockVisual(int x, int y) {
        if (room != null && level != null) {
            BlockPos pos = getBlockPos(x, y);

            // Verify this is a SmartFloorBlock
            if (level.getBlockState(pos).is(ModBlocks.DUNGEON_SMART_FLOOR.get())) {
                int textureState = 0;
                if (revealed[x][y]) {
                    if (minefield[x][y]) {
                        textureState = 10; // Mine
                    } else {
                        int localMines = adjacentMines[x][y];
                        if (localMines == 0)
                            textureState = 9; // Empty visible
                        else
                            textureState = localMines; // 1-8
                    }
                } else {
                    if (flagged[x][y]) {
                        textureState = 11; // Flag
                    } else {
                        textureState = 0; // Hidden
                    }
                }

                level.setBlock(pos, level.getBlockState(pos).setValue(SmartFloorBlock.TEXTURE_STATE, textureState), 3);
            }
        }
    }

    private void onGameLost() {
        gameActive = false;
        if (networkHandler != null) {
            networkHandler.sendToAll("Game Over! You hit a mine!");
        }

        // Reveal all mines
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (minefield[x][y] && !revealed[x][y]) {
                    revealed[x][y] = true;
                    updateBlockVisual(x, y);

                    BlockPos pos = getBlockPos(x, y);
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, pos.getX() + 0.5,
                            pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
                }
            }
        }

        BlockPos center = getBlockPos(width / 2, height / 2);
        io.netroaki.dungeonplay.util.GameUtils.playExplodeSound(level, center);
    }

    private void checkWinCondition() {
        boolean won = true;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (!minefield[x][y] && !revealed[x][y]) {
                    won = false;
                    break;
                }
            }
            if (!won)
                break;
        }

        if (won) {
            gameActive = false;
            // Send win message to players
            if (networkHandler != null) {
                networkHandler.sendToAll("Congratulations! You won!");
            }
            spawnRewardChest();
        }
    }

    private void spawnRewardChest() {
        if (room != null && level != null) {
            net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();

            // Re-calculate center pos based on room
            int centerX = bb.minX() + 1 + (width / 2); // padding + half width
            int centerZ = bb.minZ() + 1 + (height / 2);
            int centerY = bb.minY() + 1; // 1 block above floor

            BlockPos centerPos = new BlockPos(centerX, centerY, centerZ);

            // Set block to Chest
            level.setBlock(centerPos, Blocks.CHEST.defaultBlockState(), 3);

            // Set Loot Table
            net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(centerPos);
            if (be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container) {
                io.netroaki.dungeonplay.util.GameUtils.setLootTable(container,
                        io.netroaki.dungeonplay.init.ModLootTables.MINESWEEPER_REWARD, level.getRandom().nextLong());
            }
        }
    }

    public static void generateBoard(ServerLevel level, BlockPos itemPos, int width, int height) {
        // Center is the itemPos (where player is standing/looking)
        level.setBlock(itemPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);

        int startX = itemPos.getX() - (width / 2);
        int startZ = itemPos.getZ() - (height / 2);
        int y = itemPos.getY() - 1; // Floor is below player/master

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < height; z++) {
                BlockPos floorPos = new BlockPos(startX + x, y, startZ + z);

                // Let's place Smart Floor everywhere
                level.setBlock(floorPos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState(), 3);

                // Clear space above
                level.setBlock(floorPos.above(), Blocks.AIR.defaultBlockState(), 3);
            }
        }

        // Place Puzzle Master at center (above floor)
        level.setBlock(itemPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);
    }

    public boolean isMine(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        return minefield[x][y];
    }

    public int getAdjacentMines(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return 0;
        }
        return adjacentMines[x][y];
    }

    public boolean isRevealed(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        return revealed[x][y];
    }

    public boolean isFlagged(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return false;
        return flagged[x][y];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Room getRoom() {
        return room;
    }

    public PlatformNetworkHandler getNetworkHandler() {
        return networkHandler;
    }
}
