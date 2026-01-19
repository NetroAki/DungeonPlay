package io.netroaki.dungeonplay.network;

public class NetworkHolder {
    private static PlatformNetworkHandler INSTANCE;

    public static void set(PlatformNetworkHandler instance) {
        INSTANCE = instance;
    }

    public static PlatformNetworkHandler get() {
        return INSTANCE;
    }
}
