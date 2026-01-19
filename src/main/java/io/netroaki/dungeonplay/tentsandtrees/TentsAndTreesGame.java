package io.netroaki.dungeonplay.tentsandtrees;

import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.network.PlatformNetworkHandler;
import io.netroaki.dungeonplay.util.GameUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class TentsAndTreesGame extends LootGame<TentsAndTreesGame> {
    private Room room;
    private PlatformNetworkHandler networkHandler;
    private ServerLevel level;

    private int width;
    private int height;

    // Cell states: 0=Empty(Hidden), 1=Tree, 2=Tent(Hidden)
    // Actually, Tents and Trees logic:
    // User sees Trees. User places Tents.
    // So we need "Solution" (where tents are) vs "User State" (what user placed).
    // State:
    // 0: Empty
    // 1: Tree (Fixed)
    // 2: Tent (User placed)
    // 3: Marked (User marked empty)

    private int[][] board; // 0=Empty, 1=Tree
    private int[][] userState; // 0=Empty, 1=Tent, 2=Marked

    // States for rendering mapping:
    // Empty -> 14
    // Tree -> 15
    // Tent -> 16
    // Marked -> 17

    // We also need row/col clues.
    // For now, let's implement the core interaction and win condition first without
    // border clues to verify logic.
    // (We'll add border clues if needed, or rely on HUD/Chat for now?)
    // Clues are critical. Let's just store them for now.
    private int[] rowClues;
    private int[] colClues;

    private boolean generated = false;
    private boolean solved = false;
    private int moveCount = 0;

    public TentsAndTreesGame(String id, Room room, PlatformNetworkHandler networkHandler, ServerLevel level) {
        super(id);
        this.room = room;
        this.networkHandler = networkHandler;
        this.level = level;
    }

    // Factory method wrapper
    // Factory method wrapper
    public static void generateBoard(ServerLevel level, BlockPos center, int widthInput, int heightInput) {
        int w = Math.min(Math.max(widthInput, 5), 20);
        int h = Math.min(Math.max(heightInput, 5), 20);

        int startX = center.getX() - (w / 2);
        int startZ = center.getZ() - (h / 2);
        int y = center.getY() - 1;

        for (int x = 0; x < w; x++) {
            for (int z = 0; z < h; z++) {
                BlockPos floorPos = new BlockPos(startX + x, y, startZ + z);
                level.setBlock(floorPos,
                        io.netroaki.dungeonplay.init.ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState()
                                .setValue(io.netroaki.dungeonplay.block.SmartFloorBlock.TEXTURE_STATE, 14),
                        3); // 14 = Tents Empty
                level.setBlock(floorPos.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
        }
        level.setBlock(center, io.netroaki.dungeonplay.init.ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);
    }

    @Override
    public PlatformNetworkHandler getNetworkHandler() {
        return networkHandler;
    }

    public void click(ServerPlayer player, BlockPos pos) {
        if (!generated || solved)
            return;

        // Calculate relative pos
        int relX = pos.getX() - (room.getBoundingBox().minX() + 1);
        int relZ = pos.getZ() - (room.getBoundingBox().minZ() + 1);

        // Invert Z because Minecraft Z grows South, but usually we think 0 at top.
        // Let's stick to X=X, Y=Z for grid.

        if (relX < 0 || relX >= width || relZ < 0 || relZ >= height)
            return;

        // Logic:
        // If Tree -> Do nothing
        // If Empty -> Tent -> Marked -> Empty

        if (board[relX][relZ] == 1) {
            // Tree
            return;
        }

        // Cycle user state
        int current = userState[relX][relZ];
        int next = (current + 1) % 3; // 0->1->2->0

        userState[relX][relZ] = next;
        moveCount++;

        // Update Visual
        updateVisual(relX, relZ);

        GameUtils.playClickSound(level, pos);

        checkWinCondition(player);
        sendGameUpdate(); // Update HUD
    }

    private void updateVisual(int x, int y) {
        int state = 14; // Default Empty
        if (board[x][y] == 1) {
            state = 15; // Tree
        } else {
            // User state
            if (userState[x][y] == 1)
                state = 16; // Tent
            else if (userState[x][y] == 2)
                state = 17; // Marked
        }

        BlockPos pos = new BlockPos(
                room.getBoundingBox().minX() + 1 + x,
                room.getBoundingBox().minY(),
                room.getBoundingBox().minZ() + 1 + y);

        if (level.getBlockState(pos).is(io.netroaki.dungeonplay.init.ModBlocks.DUNGEON_SMART_FLOOR.get())) {
            level.setBlock(pos, level.getBlockState(pos)
                    .setValue(io.netroaki.dungeonplay.block.SmartFloorBlock.TEXTURE_STATE, state), 3);
        }
    }

    private void checkWinCondition(ServerPlayer checkingPlayer) {
        // Validate
        // 1. Tents match Trees count (implied by 1:1 check below, or simple count)
        // 2. Tents don't touch
        // 3. Row/Col clues match
        // 4. Each Tent adjacent to Tree? (1:1 matching is hard to verify without max
        // flow,
        // but usually puzzles are unique. Let's check constraints.)

        // Constraint 1: Row/Col counts
        for (int x = 0; x < width; x++) {
            int c = 0;
            for (int y = 0; y < height; y++) {
                if (userState[x][y] == 1)
                    c++;
            }
            if (c != colClues[x])
                return;
        }
        for (int y = 0; y < height; y++) {
            int c = 0;
            for (int x = 0; x < width; x++) {
                if (userState[x][y] == 1)
                    c++;
            }
            if (c != roClues(y))
                return;
        }

        // Constraint 2: Tents don't touch
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (userState[x][y] == 1) {
                    // Check 8 neighbors
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            if (dx == 0 && dy == 0)
                                continue;
                            int nx = x + dx, ny = y + dy;
                            if (valid(nx, ny) && userState[nx][ny] == 1)
                                return; // Touching!
                        }
                    }
                }
            }
        }

        // Constraint 3: Each tent adjacent to at least one tree.
        // (This + counts + no touch is usually sufficient for valid puzzles).
        int tents = 0;
        int trees = 0;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (board[x][y] == 1)
                    trees++;
                if (userState[x][y] == 1) {
                    tents++;
                    boolean adjTree = false;
                    // Check 4 orthogonal neighbors
                    if (isTree(x + 1, y) || isTree(x - 1, y) || isTree(x, y + 1) || isTree(x, y - 1)) {
                        adjTree = true;
                    }
                    if (!adjTree)
                        return; // Tent not next to tree
                }
            }
        }

        if (tents != trees)
            return;

        // WIN!
        solved = true;
        // Effects
        BlockPos center = new BlockPos(
                (room.getBoundingBox().minX() + room.getBoundingBox().maxX()) / 2,
                room.getBoundingBox().minY() + 1,
                (room.getBoundingBox().minZ() + room.getBoundingBox().maxZ()) / 2);
        GameUtils.playExplodeSound(level, center);
        sendGameUpdate();

        checkingPlayer.displayClientMessage(Component.literal("§a§lSolved! Tents & Trees cleared!"), false);
        // Spawn loot
        // Spawn loot
        spawnRewardChest();
    }

    private void spawnRewardChest() {
        BlockPos center = new BlockPos(
                (room.getBoundingBox().minX() + room.getBoundingBox().maxX()) / 2,
                room.getBoundingBox().minY() + 1,
                (room.getBoundingBox().minZ() + room.getBoundingBox().maxZ()) / 2);
        level.setBlock(center, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 3);

        net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(center);
        if (be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container) {
            GameUtils.setLootTable(container, io.netroaki.dungeonplay.init.ModLootTables.MINESWEEPER_REWARD,
                    level.getRandom().nextLong());
        }
    }

    private boolean valid(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private boolean isTree(int x, int y) {
        return valid(x, y) && board[x][y] == 1;
    }

    private int roClues(int y) {
        return rowClues[y];
    } // Helper

    private void sendGameUpdate() {
        AABB box = new AABB(room.getBoundingBox().minX(), room.getBoundingBox().minY(), room.getBoundingBox().minZ(),
                room.getBoundingBox().maxX(), room.getBoundingBox().maxY(), room.getBoundingBox().maxZ()).inflate(10);

        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, box);
        Component msg = Component.literal(String.format("Tents: %d | Moves: %d", countTents(), moveCount)); // TODO: Add
                                                                                                            // Total
                                                                                                            // Trees?
        for (ServerPlayer p : players) {
            p.displayClientMessage(msg, true);
        }
    }

    private int countTents() {
        int c = 0;
        for (int[] row : userState)
            for (int val : row)
                if (val == 1)
                    c++;
        return c;
    }

    public void initializeGame() {
        if (generated)
            return;

        this.width = room.getBoundingBox().getXSpan() - 2;
        this.height = room.getBoundingBox().getZSpan() - 2;

        board = new int[width][height];
        userState = new int[width][height];
        rowClues = new int[height];
        colClues = new int[width];

        generatePuzzle();

        generated = true;
        updateAllVisuals();
    }

    private void generatePuzzle() {
        // Algorithm:
        // 1. Place Tents randomly (no touch)
        // 2. Place Trees (adj to tents)
        // 3. Calculate clues
        // 4. Clear tents from board (this becomes solution to find) -> Actually we keep
        // solution mainly for debug?
        // Wait, we need to present Trees to user, and Empty board.
        // So `board` stores Trees. `solutionTents` (optional) stores tents.

        int[][] tempTents = new int[width][height];
        RandomSource rand = level.random;

        // Try filling ~20% density?
        int targetTents = (width * height) / 5;

        for (int i = 0; i < targetTents * 20; i++) { // Max attempts
            int x = rand.nextInt(width);
            int y = rand.nextInt(height);

            if (tempTents[x][y] == 1)
                continue;

            // Check no touch
            boolean ok = true;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0)
                        continue;
                    int nx = x + dx, ny = y + dy;
                    if (valid(nx, ny) && tempTents[nx][ny] == 1)
                        ok = false;
                }
            }

            if (ok) {
                // Try placing a tree
                // Pick random free orthogonal spot
                List<int[]> opts = new ArrayList<>();
                if (valid(x + 1, y) && tempTents[x + 1][y] == 0 && board[x + 1][y] == 0)
                    opts.add(new int[] { x + 1, y });
                if (valid(x - 1, y) && tempTents[x - 1][y] == 0 && board[x - 1][y] == 0)
                    opts.add(new int[] { x - 1, y });
                if (valid(x, y + 1) && tempTents[x][y + 1] == 0 && board[x][y + 1] == 0)
                    opts.add(new int[] { x, y + 1 });
                if (valid(x, y - 1) && tempTents[x][y - 1] == 0 && board[x][y - 1] == 0)
                    opts.add(new int[] { x, y - 1 });

                if (!opts.isEmpty()) {
                    tempTents[x][y] = 1; // Place tent
                    int[] treePos = opts.get(rand.nextInt(opts.size()));
                    board[treePos[0]][treePos[1]] = 1; // Place Tree
                }
            }
        }

        // Calculate clues
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (tempTents[x][y] == 1) {
                    colClues[x]++;
                    rowClues[y]++;
                }
            }
        }
    }

    private void updateAllVisuals() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                updateVisual(x, y);
            }
        }
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putInt("Width", width);
        tag.putInt("Height", height);
        tag.putBoolean("Generated", generated);
        tag.putBoolean("Solved", solved);
        tag.putInt("Moves", moveCount);

        tag.putIntArray("RowClues", rowClues);
        tag.putIntArray("ColClues", colClues);

        // Serialize arrays
        byte[] boardBytes = new byte[width * height];
        byte[] userBytes = new byte[width * height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                boardBytes[x * height + y] = (byte) board[x][y];
                userBytes[x * height + y] = (byte) userState[x][y];
            }
        }
        tag.putByteArray("Board", boardBytes);
        tag.putByteArray("UserState", userBytes);
    }

    @Override
    public void load(CompoundTag tag) {
        width = tag.getInt("Width");
        height = tag.getInt("Height");
        generated = tag.getBoolean("Generated");
        solved = tag.getBoolean("Solved");
        moveCount = tag.getInt("Moves");

        rowClues = tag.getIntArray("RowClues");
        colClues = tag.getIntArray("ColClues");

        board = new int[width][height];
        userState = new int[width][height];

        byte[] b = tag.getByteArray("Board");
        byte[] u = tag.getByteArray("UserState");

        if (b.length == width * height) {
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    board[x][y] = b[x * height + y];
                    userState[x][y] = u[x * height + y];
                }
            }
        }
    }
}