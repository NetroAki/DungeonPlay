package io.netroaki.dungeonplay;

import io.netroaki.dungeonplay.game.LootGame;

/**
 * Interface for game creation factories
 */
public interface GameFactory<T extends LootGame> {
    /**
     * Create a game instance in a room
     */
    T createGame(Object room);
}