package io.netroaki.dungeonplay.mastermind;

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
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class MastermindGame extends LootGame<MastermindGame> {
    private Room room;
    private ServerLevel level;

    // Game params
    private static final int CODE_LENGTH = 4;
    private static final int MAX_ATTEMPTS = 10;
    private static final int COLOR_COUNT = 6;

    // Board state
    private int[] secretCode = new int[CODE_LENGTH];
    private int currentRow = 0;
    private int[] currentGuess = new int[CODE_LENGTH];
    private boolean isGameActive = false;

    // Visual mappings (Texture IDs)
    // 29-34 are Candy Crush colors (Red, Blue, Green, Yellow, Purple, Orange)
    private static final int TEXTURE_BASE = 29;

    // Feedback mappings
    private static final int ID_BLACK = 35; // Correct pos
    private static final int ID_WHITE = 36; // Wrong pos
    private static final int ID_EMPTY = 37; // Empty hole

    public MastermindGame(String id, Room room, Object networkHandler, ServerLevel level) {
        super(id);
        this.room = room;
        this.level = level;

        // Initialize guess buffer with -1 (empty)
        Arrays.fill(currentGuess, -1);
    }

    @Override
    public io.netroaki.dungeonplay.network.PlatformNetworkHandler getNetworkHandler() {
        return null;
    }

    @Override
    public void tick() {
        // No ticking logic needed for turn-based game
    }

    // Start a new game
    public void start() {
        isGameActive = true;
        currentRow = 0;
        Arrays.fill(currentGuess, -1);

        // Generate random code
        Random rand = new Random();
        for (int i = 0; i < CODE_LENGTH; i++) {
            secretCode[i] = rand.nextInt(COLOR_COUNT);
        }

        // Clear board visual
        clearBoard();

        // Draw initial empty row
        drawRow(0);
    }

    private void clearBoard() {
        // Clear logic would go here if we wanted to visually reset everything
        // For now we just overwrite rows as we play
    }

    public void click(ServerPlayer player, BlockPos pos) {
        if (!isGameActive) {
            checkStart(pos, player);
            return;
        }

        // Get relative coords for the current row
        BlockPos center = getCenter();
        int relativeX = pos.getX() - center.getX();
        int relativeZ = pos.getZ() - center.getZ();

        // Check if clicking Submit button (let's say it's at Z=1 for now, or X=-2)
        // Simplified: Clicking the "Result" area submits, clicking "Guess" area cycles
        // colors

        // Layout:
        // Rows increase in Z? Or X? Let's say Z increases with attempts.
        // X 0-3: Guess Slots
        // X 4-5: Feedback Slots (2x2 grid in 2 block spaces? or 4 blocks line)
        // Let's use X 4-7 for Feedback to be clear

        // We render rows starting from Z=0 (bottom/closest) to Z=9 (top/farthest)
        // Adjust relative Z to match currentRow

        // Check if click is in valid range
        int rowZ = relativeZ; // simple mapping

        if (rowZ != currentRow) {
            // Can only modify current row
            return;
        }

        if (relativeX >= 0 && relativeX < CODE_LENGTH) {
            // Clicked a guess slot -> Cycle color
            int slot = relativeX;
            currentGuess[slot] = (currentGuess[slot] + 1) % COLOR_COUNT;
            GameUtils.playClickSound(level, pos);
            updateSlotVisual(currentRow, slot, currentGuess[slot]);
        } else if (relativeX >= CODE_LENGTH) {
            // Clicked outside guess area (feedback area) -> Submit guess
            submitGuess(player);
        }
    }

    private void checkStart(BlockPos pos, ServerPlayer player) {
        if (pos.equals(getCenter())) {
            start();
            player.sendSystemMessage(Component.literal("Mastermind Started! Break the 4-color code."));
        }
    }

    private void submitGuess(ServerPlayer player) {
        // validate full guess
        for (int color : currentGuess) {
            if (color == -1) {
                player.sendSystemMessage(Component.literal("Fill all slots first!"));
                return;
            }
        }

        // Calculate feedback
        int blacks = 0;
        int whites = 0;

        boolean[] codeUsed = new boolean[CODE_LENGTH];
        boolean[] guessUsed = new boolean[CODE_LENGTH];

        // 1. Check Blacks (Exact matches)
        for (int i = 0; i < CODE_LENGTH; i++) {
            if (currentGuess[i] == secretCode[i]) {
                blacks++;
                codeUsed[i] = true;
                guessUsed[i] = true;
            }
        }

        // 2. Check Whites (Color matches)
        for (int i = 0; i < CODE_LENGTH; i++) {
            if (guessUsed[i])
                continue;

            for (int j = 0; j < CODE_LENGTH; j++) {
                if (!codeUsed[j] && currentGuess[i] == secretCode[j]) {
                    whites++;
                    codeUsed[j] = true;
                    break;
                }
            }
        }

        // Render feedback
        drawFeedback(currentRow, blacks, whites);
        GameUtils.playNoteSound(level, getCenter(), 1.0f);

        // Check Win
        if (blacks == CODE_LENGTH) {
            win(player);
            return;
        }

        // Next turn
        currentRow++;
        if (currentRow >= MAX_ATTEMPTS) {
            lose(player);
        } else {
            // Prepare next row
            Arrays.fill(currentGuess, -1);
            drawRow(currentRow);
        }
    }

    private void win(ServerPlayer player) {
        isGameActive = false;
        player.sendSystemMessage(Component.literal("Code Broken! You Win!"));
        GameUtils.playSound(level, getCenter(), net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                1.0f, 1.0f);
        spawnReward();
    }

    private void lose(ServerPlayer player) {
        isGameActive = false;
        player.sendSystemMessage(Component.literal("Game Over! The code was: " +
                colorName(secretCode[0]) + " " + colorName(secretCode[1]) + " " +
                colorName(secretCode[2]) + " " + colorName(secretCode[3])));
        GameUtils.playExplodeSound(level, getCenter());
    }

    private String colorName(int id) {
        return switch (id) {
            case 0 -> "Red";
            case 1 -> "Blue";
            case 2 -> "Green";
            case 3 -> "Yellow";
            case 4 -> "Purple";
            case 5 -> "Orange";
            default -> "?";
        };
    }

    private void spawnReward() {
        BlockPos center = getCenter();
        level.setBlock(center, Blocks.CHEST.defaultBlockState(), 3);
        net.minecraft.world.level.block.entity.BlockEntity be = level.getBlockEntity(center);
        if (be instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity container) {
            GameUtils.setLootTable(container, ModLootTables.MINESWEEPER_REWARD, level.getRandom().nextLong());
        }
    }

    // --- Visualization ---

    private void drawRow(int row) {
        // Draw 4 empty slots
        for (int i = 0; i < CODE_LENGTH; i++) {
            updateSlotVisual(row, i, -1);
        }
        // Draw empty feedback
        drawFeedback(row, 0, 0);
    }

    private void updateSlotVisual(int row, int slot, int colorIndex) {
        BlockPos center = getCenter();
        // Layout: X=slot, Z=row.
        BlockPos pos = center.offset(slot, 0, row);

        int textureId;
        if (colorIndex == -1) {
            // Should have an "empty slot" texture, reuse lights out off for now?
            // Or just use texture_state=0 (default) but creates visual issues.
            // Let's use default "smart floor" (state 0) for empty slot
            textureId = 0;
        } else {
            textureId = TEXTURE_BASE + colorIndex;
        }

        setBlock(pos, textureId);
    }

    private void drawFeedback(int row, int blacks, int whites) {
        BlockPos center = getCenter();
        // Feedback starts at X=4
        int startX = 4;

        // We have 4 slots for feedback
        for (int i = 0; i < 4; i++) {
            BlockPos pos = center.offset(startX + i, 0, row);
            int textureId = ID_EMPTY;

            if (blacks > 0) {
                textureId = ID_BLACK;
                blacks--;
            } else if (whites > 0) {
                textureId = ID_WHITE;
                whites--;
            }

            setBlock(pos, textureId);
        }
    }

    private void setBlock(BlockPos pos, int state) {
        level.setBlock(pos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState()
                .setValue(io.netroaki.dungeonplay.block.SmartFloorBlock.TEXTURE_STATE, state), 3);
    }

    public static void generateBoard(ServerLevel level, BlockPos center) {
        // Clean area for 8x10 board
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 10; z++) {
                BlockPos pos = center.offset(x, 0, z);
                level.setBlock(pos, ModBlocks.DUNGEON_SMART_FLOOR.get().defaultBlockState(), 3);
            }
        }
    }

    public BlockPos getCenter() {
        // Center of room relative calculation
        // Adjust to ensure we have space.
        // We'll treat "center" as the bottom-left corner (0,0) of the board for
        // simplicity
        // in the click handlers logic above.
        return new BlockPos(
                (int) (room.getBoundingBox().minX() + 1),
                room.getBoundingBox().minY() + 1,
                (int) (room.getBoundingBox().minZ() + 1));
    }

    @Override
    public void save(CompoundTag tag) {
        tag.putIntArray("SecretCode", secretCode);
        tag.putInt("CurrentRow", currentRow);
        tag.putIntArray("CurrentGuess", currentGuess);
        tag.putBoolean("IsGameActive", isGameActive);
    }

    @Override
    public void load(CompoundTag tag) {
        secretCode = tag.getIntArray("SecretCode");
        currentRow = tag.getInt("CurrentRow");
        currentGuess = tag.getIntArray("CurrentGuess");
        isGameActive = tag.getBoolean("IsGameActive");
    }
}
