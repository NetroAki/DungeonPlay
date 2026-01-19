package io.netroaki.dungeonplay.command;

import io.netroaki.dungeonplay.minesweeper.MinesweeperStructureGenerator;

/**
 * Command for generating dungeon structures
 */
public class GenerateDungeonCommand {

    public static void register(Object dispatcher) {
        // Platform-specific implementation will register the actual command
        // This is a placeholder for the interface
    }

    /**
     * Generate a Minesweeper dungeon room
     * @param level The game level
     * @param pos The position to generate at
     */
    public static void generateMinesweeperRoom(Object level, Object pos) {
        MinesweeperStructureGenerator.generateMinesweeperRoom(level, pos);
    }

    /**
     * Get the dimensions of the Minesweeper room
     */
    public static int getRoomWidth() {
        return MinesweeperStructureGenerator.getRoomWidth();
    }

    public static int getRoomLength() {
        return MinesweeperStructureGenerator.getRoomLength();
    }

    public static int getRoomHeight() {
        return MinesweeperStructureGenerator.getRoomHeight();
    }
}