package io.netroaki.dungeonplay;

import dev.architectury.platform.forge.EventBuses;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("dungeonplay")
public class DungeonPlayForge {
    public static final Logger LOGGER = LogManager.getLogger();

    public DungeonPlayForge() {
        LOGGER.info("DungeonPlay Forge 1.20.1 initializing...");
        // Register the mod event bus for Architectury
        EventBuses.registerModEventBus("dungeonplay", FMLJavaModLoadingContext.get().getModEventBus());
        DungeonPlay.init();
        io.netroaki.dungeonplay.network.NetworkHolder.set(new io.netroaki.dungeonplay.network.ForgeNetworkHandler());
        io.netroaki.dungeonplay.network.ForgeNetworkHandler.init();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        LOGGER.info("DungeonPlay Forge 1.20.1 initialization complete!");
    }

    private void onRegisterCommands(net.minecraftforge.event.RegisterCommandsEvent event) {
        io.netroaki.dungeonplay.command.GenerateMinesweeperCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateLightsOutCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateTentsAndTreesCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateSimonCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateWhackAMoleCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateCandyCrushCommand.register(event.getDispatcher());
        io.netroaki.dungeonplay.command.GenerateMastermindCommand.register(event.getDispatcher());
    }
}
