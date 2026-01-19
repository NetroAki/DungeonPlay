package io.netroaki.dungeonplay.platform;

/**
 * Platform helper interface for platform-specific operations.
 */
public interface IPlatformHelper {
    /**
     * Gets the name of the current platform (Forge, Fabric, or NeoForge)
     */
    String getPlatformName();

    /**
     * Checks if a given mod is loaded.
     */
    boolean isModLoaded(String modId);

    /**
     * Gets the version of the mod.
     */
    String getModVersion();

    /**
     * Gets the MC version.
     */
    String getMinecraftVersion();
    
    /**
     * Gets the current loader name (forge, fabric, neoforge)
     */
    String getLoaderName();
}