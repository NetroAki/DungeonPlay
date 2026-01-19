package io.netroaki.dungeonplay;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("dungeonplay")
public class DungeonPlayNeoForge {
    public static final Logger LOGGER = LogManager.getLogger();

    public DungeonPlayNeoForge(IEventBus modBus) {
        LOGGER.info("DungeonPlay NeoForge 1.21.1 initializing...");
        DungeonPlay.init();
        io.netroaki.dungeonplay.network.NetworkHolder.set(new io.netroaki.dungeonplay.network.NeoForgeNetworkHandler());
        modBus.addListener(io.netroaki.dungeonplay.network.NeoForgeNetworkHandler::registerPayloads);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        LOGGER.info("DungeonPlay NeoForge 1.21.1 initialization complete!");
    }

    private void onRegisterCommands(net.neoforged.neoforge.event.RegisterCommandsEvent event) {
        io.netroaki.dungeonplay.command.GenerateMinesweeperCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateLightsOutCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateTentsAndTreesCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateSimonCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateWhackAMoleCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateCandyCrushCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateMastermindCommand.register(event.getDispatcher());
    }
}
