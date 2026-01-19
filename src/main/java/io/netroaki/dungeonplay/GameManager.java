package io.netroaki.dungeonplay;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Manages game registration and creation.
 * Platform-agnostic interface for game factory management.
 */
public class GameManager {
    private static final Random RANDOM = new Random();
    private static final Map<GameType, GameFactory<?>> GAME_FACTORIES = new HashMap<>();

    /**
     * Registers a game factory for a specific game type
     */
    public static void registerGame(GameType gameType, GameFactory<?> factory) {
        GAME_FACTORIES.put(gameType, factory);
    }

    /**
     * Creates a random game in a room (preferred method)
     */
    public static LootGame<?> createRandomGame(Object room) {
        GameType[] gameTypes = GameType.values();
        GameType randomType = gameTypes[RANDOM.nextInt(gameTypes.length)];

        return createSpecificGame(randomType, room);
    }

    /**
     * Creates a specific game type in a room (preferred method)
     */
    @SuppressWarnings("unchecked")
    public static LootGame<?> createSpecificGame(GameType gameType, Object room) {
        GameFactory<?> factory = GAME_FACTORIES.get(gameType);
        if (factory == null) {
            return null;
        }

        return (LootGame<?>) factory.createGame(room);
    }

    /**
     * Gets all available game types
     */
    public static GameType[] getAllGameTypes() {
        return GameType.values();
    }

    /**
     * Checks if a game type is registered
     */
    public static boolean isGameRegistered(GameType gameType) {
        return GAME_FACTORIES.containsKey(gameType);
    }

    /**
     * Get the factory for a game type
     */
    public static GameFactory<?> getFactory(GameType gameType) {
        return GAME_FACTORIES.get(gameType);
    }
}