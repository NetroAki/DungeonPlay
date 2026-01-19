package io.netroaki.dungeonplay;

import io.netroaki.dungeonplay.network.FabricNetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DungeonPlayFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricNetworkHandler.registerClientPackets();
    }
}
