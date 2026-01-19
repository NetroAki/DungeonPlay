package io.netroaki.dungeonplay.lightsout;

import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.network.PlatformNetworkHandler;
import io.netroaki.dungeonplay.init.ModBlocks;
import io.netroaki.dungeonplay.block.SmartFloorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

public class LightsOutGame extends LootGame<LightsOutGame> {
    private final Room room;
    private final PlatformNetworkHandler networkHandler;
    private final ServerLevel level;

    private boolean[][] lights;
    private int width;
    private int height;
    private boolean solved;

    public LightsOutGame(String id, Room room, PlatformNetworkHandler networkHandler, ServerLevel level) {
        super(id);
        this.room = room;
        this.networkHandler = networkHandler;
        this.level = level;

        // Dynamic size from room
        this.width = room.getBoundingBox().getXSpan() - 2;
        this.height = room.getBoundingBox().getZSpan() - 2;
        if (this.width % 2 == 0)
            this.width--;

        initializeGame();
        scramble();
    }

    private void initializeGame() {
        lights = new boolean[width][height];
        solved = false;
    }

    private void scramble() {
        // Scramble by simulating clicks to ensure it's solvable
        int clicks = width * height * 2;
        for (int i = 0; i < clicks; i++) {
            int x = (int) (Math.random() * width);
            int y = (int) (Math.random() * height);
            togglePattern(x, y);
        }
        updateAllVisuals();
    }

    private void togglePattern(int x, int y) {
        toggle(x, y);
        toggle(x + 1, y);
        toggle(x - 1, y);
        toggle(x, y + 1);
        toggle(x, y - 1);
    }

    private void toggle(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            lights[x][y] = !lights[x][y];
        }
    }

    private int moves;

    // In initializeGame:
    // moves = 0;

    public void click(int x, int y) {
        if (solved)
            return;
        if (x < 0 || x >= width || y < 0 || y >= height)
            return;

        togglePattern(x, y);
        updateVisualsAround(x, y);
        moves++;

        if (level != null && room != null) {
            io.netroaki.dungeonplay.util.GameUtils.playClickSound(level, getBlockPos(x, y));
        }

        checkWin();
        sendGameUpdate();
    }

    private void sendGameUpdate() {
        if (room != null && level != null && !solved) {
            String msg = "Moves: " + moves;
            net.minecraft.network.chat.Component component = net.minecraft.network.chat.Component.literal(msg);

            net.minecraft.world.phys.AABB bb = net.minecraft.world.phys.AABB.of(room.getBoundingBox()).inflate(10);

            for (net.minecraft.server.level.ServerPlayer player : level.players()) {
                if (bb.contains(player.position())) {
                    player.displayClientMessage(component, true);
                }
            }
        }
    }

    private void checkWin() {
        boolean allOff = true;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (lights[x][y]) {
                    allOff = false;
                    break;
                }
            }
        }

        if (allOff) {
            solved = true;
            if (networkHandler != null) {
                networkHandler.sendToAll("Lights Out Solved!");
            }
            if (level != null) {
                BlockPos center = getBlockPos(width / 2, height / 2);
                io.netroaki.dungeonplay.util.GameUtils.playExplodeSound(level, center);
                // Spawn reward chest?
                spawnRewardChest();
            }
        }
    }

    private void spawnRewardChest() {
        if (room != null && level != null) {
            net.minecraft.world.level.levelgen.structure.BoundingBox bb = room.getBoundingBox();

            int centerX = bb.minX() + 1 + (width / 2);
            int centerZ = bb.minZ() + 1 + (height / 2);
            int centerY = bb.minY() + 1;

            BlockPos centerPos = new BlockPos(centerX, centerY, centerZ);

            level.setBlock(centerPos, Blocks.CHEST.defaultBlockState(), 3);

            // Reuse Minesweeper loot table for now or a generic one
            // We can add a specialized table later
            net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(centerPos);
            if (be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container) {
                // Using Minesweeper reward as placeholder
                io.netroaki.dungeonplay.util.GameUtils.setLootTable(container,
                        io.netroaki.dungeonplay.init.ModLootTables.MINESWEEPER_REWARD, level.getRandom().nextLong());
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

    private void updateAllVisuals() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                updateBlockVisual(x, y);
            }
        }
    }

    private void updateVisualsAround(int x, int y) {
        updateBlockVisual(x, y);
        updateBlockVisual(x + 1, y);
        updateBlockVisual(x - 1, y);
        updateBlockVisual(x, y + 1);
        updateBlockVisual(x, y - 1);
    }

    private void updateBlockVisual(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return;

        if (room != null && level != null) {
            BlockPos pos = getBlockPos(x, y);

            if (level.getBlockState(pos).is(ModBlocks.DUNGEON_SMART_FLOOR.get())) {
                int textureState = lights[x][y] ? 13 : 12; // 13=On, 12=Off
                level.setBlock(pos, level.getBlockState(pos).setValue(SmartFloorBlock.TEXTURE_STATE, textureState), 3);
            }
        }
    }

    @Override
    public PlatformNetworkHandler getNetworkHandler() {
        return networkHandler;
    }

    @Override
    public void save(net.minecraft.nbt.CompoundTag tag) {
        tag.putInt("Width", width);
        tag.putInt("Height", height);
        tag.putBoolean("Solved", solved);
        tag.putInt("Moves", moves);

        byte[] data = new byte[width * height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                data[x * height + y] = (byte) (lights[x][y] ? 1 : 0);
            }
        }
        tag.putByteArray("Lights", data);
    }

    @Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        width = tag.getInt("Width");
        height = tag.getInt("Height");
        solved = tag.getBoolean("Solved");
        moves = tag.getInt("Moves");

        initializeGame();

        byte[] data = tag.getByteArray("Lights");
        if (data.length == width * height) {
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    lights[x][y] = data[x * height + y] == 1;
                }
            }
        }
    }

    public Room getRoom() {
        return room;
    }

    // Static helper to generate board blocks
    public static void generateBoard(ServerLevel level, BlockPos itemPos, int width, int height) {
        // Center is the itemPos (where player is standing/looking)
        level.setBlock(itemPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);

        int startX = itemPos.getX() - (width / 2);
        int startZ = itemPos.getZ() - (height / 2);
        int y = itemPos.getY() - 1;

        for (int x = 0; x < width; x++) {
            for (int z = 0; z < height; z++) {
                BlockPos floorPos = new BlockPos(startX + x, y, startZ + z);
                level.setBlock(floorPos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState(), 3);
                level.setBlock(floorPos.above(), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        level.setBlock(itemPos, ModBlocks.PUZZLE_MASTER.get().defaultBlockState(), 3);
    }
}