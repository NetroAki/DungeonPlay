package io.netroaki.dungeonplay.simon;

import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.init.ModBlocks;
import io.netroaki.dungeonplay.init.ModLootTables;
import io.netroaki.dungeonplay.util.GameUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

public class SimonGame extends LootGame<SimonGame> {
    private Room room;
    private ServerLevel level;
    private List<Integer> sequence = new ArrayList<>();
    private int inputIndex = 0;
    private int round = 0;

    // States:
    // 0: Waiting for Start
    // 1: Playing Sequence
    // 2: Waiting for Input
    // 3: Game Over / Won
    private int gameState = 0;

    private int ticks = 0;
    private int displayIndex = 0;
    private int flashTicks = 0;

    // 0=N(Red), 1=E(Green), 2=S(Blue), 3=W(Yellow)
    private static final int COLOR_RED = 0;
    private static final int COLOR_GREEN = 1;
    private static final int COLOR_BLUE = 2;
    private static final int COLOR_YELLOW = 3;

    public SimonGame(String id, Room room, Object networkHandler, ServerLevel level) {
        super(id);
        this.room = room;
        this.level = level;
    }

    @Override
    public io.netroaki.dungeonplay.network.PlatformNetworkHandler getNetworkHandler() {
        return null;
    }

    @Override
    public void tick() {
        if (gameState == 1) { // Playing Sequence
            ticks++;
            if (flashTicks > 0) {
                flashTicks--;
                if (flashTicks == 0) {
                    updateVisuals();
                    ticks = 0;
                }
            } else if (ticks >= 15) { // Delay between notes
                if (displayIndex < sequence.size()) {
                    int color = sequence.get(displayIndex);
                    displayIndex++;
                    flashTicks = 10;
                    flashLight(color, true);
                    playSound(color);
                } else {
                    gameState = 2;
                    inputIndex = 0;
                    sendGameUpdate();
                }
                ticks = 0;
            }
        }
    }

    private void startRound() {
        round++;
        sequence.add(level.random.nextInt(4));
        gameState = 1;
        displayIndex = 0;
        ticks = 0;
        flashTicks = 0;
        updateVisuals();
        sendGameUpdate();
    }

    public void click(ServerPlayer player, BlockPos pos) {
        if (gameState == 0) {
            checkStart(pos);
            return;
        }
        if (gameState != 2)
            return;

        int clickedColor = getColorFromPos(pos);
        if (clickedColor == -1)
            return;

        flashLight(clickedColor, true);
        playSound(clickedColor);

        if (clickedColor == sequence.get(inputIndex)) {
            inputIndex++;
            if (inputIndex >= sequence.size()) {
                player.sendSystemMessage(Component.literal("Round " + round + " Complete!"));
                if (round >= 10) {
                    win(player);
                } else {
                    startRound();
                }
            }
        } else {
            fail(player);
        }
    }

    private void checkStart(BlockPos pos) {
        if (pos.equals(getCenter())) {
            gameState = 0;
            sequence.clear();
            startRound();
        }
    }

    private int getColorFromPos(BlockPos pos) {
        BlockPos center = getCenter();
        if (pos.equals(center.north()))
            return COLOR_RED;
        if (pos.equals(center.east()))
            return COLOR_GREEN;
        if (pos.equals(center.south()))
            return COLOR_BLUE;
        if (pos.equals(center.west()))
            return COLOR_YELLOW;
        return -1;
    }

    public BlockPos getCenter() {
        return new BlockPos(
                (int) (room.getBoundingBox().minX() + (room.getBoundingBox().getXSpan() / 2)),
                room.getBoundingBox().minY() + 1,
                (int) (room.getBoundingBox().minZ() + (room.getBoundingBox().getZSpan() / 2)));
    }

    private void flashLight(int color, boolean on) {
        BlockPos center = getCenter();
        BlockPos target = switch (color) {
            case COLOR_RED -> center.north();
            case COLOR_GREEN -> center.east();
            case COLOR_BLUE -> center.south();
            case COLOR_YELLOW -> center.west();
            default -> null;
        };

        if (target != null) {
            int base = 18 + (color * 2);
            int state = on ? base + 1 : base;
            setBlock(target, state);
        }
    }

    private void setBlock(BlockPos pos, int state) {
        level.setBlock(pos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState()
                .setValue(io.netroaki.dungeonplay.block.SmartFloorBlock.TEXTURE_STATE, state), 3);
    }

    public static void setBlockStatic(ServerLevel level, BlockPos pos, int state) {
        level.setBlock(pos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState()
                .setValue(io.netroaki.dungeonplay.block.SmartFloorBlock.TEXTURE_STATE, state), 3);
    }

    private void updateVisuals() {
        flashLight(COLOR_RED, false);
        flashLight(COLOR_GREEN, false);
        flashLight(COLOR_BLUE, false);
        flashLight(COLOR_YELLOW, false);
    }

    private void playSound(int color) {
        float pitch = 0.5f + (color * 0.2f);
        GameUtils.playNoteSound(level, getCenter(), pitch);
    }

    private void fail(ServerPlayer player) {
        GameUtils.playExplodeSound(level, getCenter());
        sendGameUpdate();
        gameState = 0;
        sequence.clear();
        updateVisuals();
    }

    private void win(ServerPlayer player) {
        BlockPos center = getCenter();
        level.setBlock(center, Blocks.CHEST.defaultBlockState(), 3);
        net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(center);
        if (be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container) {
            GameUtils.setLootTable(container, ModLootTables.MINESWEEPER_REWARD, level.getRandom().nextLong());
        }
        player.sendSystemMessage(Component.literal("You Won Simon!"));
        gameState = 3;
    }

    public static void generateBoard(ServerLevel level, BlockPos center) {
        setBlockStatic(level, center.north(), 18);
        setBlockStatic(level, center.east(), 20);
        setBlockStatic(level, center.south(), 22);
        setBlockStatic(level, center.west(), 24);
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putInt("GameState", gameState);
        tag.putInt("Round", round);
        tag.putInt("InputIndex", inputIndex);
        tag.putIntArray("Sequence", sequence);
    }

    @Override
    public void load(CompoundTag tag) {
        gameState = tag.getInt("GameState");
        round = tag.getInt("Round");
        inputIndex = tag.getInt("InputIndex");
        sequence.clear();
        for (int i : tag.getIntArray("Sequence")) {
            sequence.add(i);
        }
    }

    public void sendGameUpdate() {
    }
}
