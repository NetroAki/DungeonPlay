package io.netroaki.dungeonplay.platform;

/**
 * Platform services for accessing platform-specific implementations
 */
public class PlatformServices {
    public static final IPlatformHelper PLATFORM = loadPlatform();
    
    private static IPlatformHelper loadPlatform() {
        // This will be implemented by platform-specific entry points
        throw new UnsupportedOperationException("Platform services not initialized");
    }
}