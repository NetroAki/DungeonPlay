package io.netroaki.dungeonplay.platform;

import java.nio.file.Path;

/**
 * Platform helper interface for platform-specific operations
 */
public interface IPlatformHelper {
    String getPlatformName();
    boolean isDevelopmentEnvironment();
    String getModVersion();
    Path getConfigDir();
}