package io.netroaki.dungeonplay.whackamole;

import io.netroaki.dungeonplay.GameFactory;
import io.netroaki.dungeonplay.GameType;
import io.netroaki.dungeonplay.GameManager;
import io.netroaki.dungeonplay.game.LootGame;
import io.netroaki.dungeonplay.api.room.Room;
import io.netroaki.dungeonplay.network.PlatformNetworkHandler;
import io.netroaki.dungeonplay.platform.PlatformServices;
import io.netroaki.dungeonplay.network.FabricNetworkHandler;
import io.netroaki.dungeonplay.network.ForgeNetworkHandler;
import io.netroaki.dungeonplay.network.NeoForgeNetworkHandler;

/**
 * Factory for creating Whack-a-Mole games
 */
public class WhackAMoleGameFactory implements GameFactory<WhackAMoleGame> {
    
    @Override
    public WhackAMoleGame createGame(Object room) {
        if (!(room instanceof Room)) {
            throw new IllegalArgumentException("Room must be an instance of Room");
        }
        
        Room gameRoom = (Room) room;
        
        // Create platform-specific network handler
        PlatformNetworkHandler networkHandler = createNetworkHandler(gameRoom);
        
        // Create the game instance
        WhackAMoleGame game = new WhackAMoleGame("whackamole_" + System.currentTimeMillis(), gameRoom, networkHandler);
        
        // Initialize network handler
        networkHandler.initializeChannel();
        networkHandler.registerGamePackets();
        
        return game;
    }
    
    private PlatformNetworkHandler createNetworkHandler(Room room) {
        String loader = PlatformServices.getPlatformHelper().getLoaderName();
        
        switch (loader.toLowerCase()) {
            case "fabric":
                return new FabricNetworkHandler(room, null);
            case "forge":
                return new ForgeNetworkHandler(room, null);
            case "neoforge":
                return new NeoForgeNetworkHandler(room, null);
            default:
                throw new UnsupportedOperationException("Unsupported platform: " + loader);
        }
    }
    
    /**
     * Register this factory with the game manager
     */
    public static void register() {
        GameManager.registerGame(GameType.WHACK_A_MOLE, new WhackAMoleGameFactory());
    }
}