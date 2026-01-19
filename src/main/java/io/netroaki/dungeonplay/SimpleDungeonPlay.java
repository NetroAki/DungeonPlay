package io.netroaki.dungeonplay;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simplified DungeonPlay mod for release
 * Focuses on working structure generation and basic gameplay
 */
public class SimpleDungeonPlay {
    public static final String MOD_ID = "dungeonplay";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        LOGGER.info("Initializing DungeonPlay mod...");

        // Register basic content
        io.netroaki.dungeonplay.init.ModBlocks.register();
        io.netroaki.dungeonplay.init.ModItems.register();
        io.netroaki.dungeonplay.init.ModCreativeTabs.register();
        io.netroaki.dungeonplay.event.ModEvents.register();

        LOGGER.info("DungeonPlay initialization complete!");
    }

    private static void registerBlocks() {
        LOGGER.info("Registering blocks...");
        // Block registration will be handled by platform-specific code
    }

    private static void registerItems() {
        LOGGER.info("Registering items...");
        // Item registration will be handled by platform-specific code
    }

    private static void registerCreativeTab() {
        LOGGER.info("Registering creative tab...");
        // Creative tab registration will be handled by platform-specific code
    }
}