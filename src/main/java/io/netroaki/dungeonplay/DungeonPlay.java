package io.netroaki.dungeonplay;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Common DungeonPlay initialization shared across all platforms
 */
public class DungeonPlay {
    public static final String MOD_ID = "dungeonplay";
    public static final Logger LOGGER = LogManager.getLogger();

    public static void init() {
        LOGGER.info("DungeonPlay mod initializing...");

        SimpleDungeonPlay.init();

        LOGGER.info("DungeonPlay initialization complete!");
    }
}
