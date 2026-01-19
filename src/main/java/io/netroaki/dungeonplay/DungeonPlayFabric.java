package io.netroaki.dungeonplay;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import io.netroaki.dungeonplay.command.GenerateMinesweeperCommand;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DungeonPlayFabric implements ModInitializer {
    public static final Logger LOGGER = LogManager.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("DungeonPlay Fabric 1.20.1 initializing...");
        DungeonPlay.init();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            GenerateMinesweeperCommand.register(dispatcher);
            io.netroaki.dungeonplay.command.GenerateLightsOutCommand.register(dispatcher);
        });
        LOGGER.info("DungeonPlay Fabric 1.20.1 initialization complete!");
    }
}
