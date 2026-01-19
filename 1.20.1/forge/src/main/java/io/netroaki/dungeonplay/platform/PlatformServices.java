package io.netroaki.dungeonplay.platform;

import java.util.ServiceLoader;

/**
 * Platform services for abstracting Forge, Fabric, and NeoForge differences.
 * Each platform provides their own implementation.
 */
public class PlatformServices {
    public static final IPlatformHelper HELPER = load(IPlatformHelper.class);

    public static <T> T load(Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        return loadedService;
    }
    
    /**
     * Get the current platform helper instance
     */
    public static IPlatformHelper getPlatformHelper() {
        return HELPER;
    }
}