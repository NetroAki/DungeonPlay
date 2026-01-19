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
        io.netroaki.dungeonplay.network.NetworkHolder.set(new io.netroaki.dungeonplay.network.FabricNetworkHandler());
        io.netroaki.dungeonplay.network.FabricNetworkHandler.registerServerPackets();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            GenerateMinesweeperCommand.register(dispatcher);
            io.netroaki.dungeonplay.command.GenerateLightsOutCommand.register(dispatcher);
            io.netroaki.dungeonplay.command.GenerateTentsAndTreesCommand.register(dispatcher);
            io.netroaki.dungeonplay.command.GenerateSimonCommand.register(dispatcher);
            io.netroaki.dungeonplay.command.GenerateWhackAMoleCommand.register(dispatcher);
            io.netroaki.dungeonplay.command.GenerateCandyCrushCommand.register(dispatcher);
            io.netroaki.dungeonplay.command.GenerateMastermindCommand.register(dispatcher);
        });
        LOGGER.info("DungeonPlay Fabric 1.20.1 initialization complete!");
    }
}
