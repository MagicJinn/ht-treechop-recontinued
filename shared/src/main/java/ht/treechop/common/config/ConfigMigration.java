package ht.treechop.common.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Both loaders now use the LOCAL default filename {@code treechop-local.toml}.
 * Older installs stored the same settings in {@code treechop-common.toml}.
 */
public final class ConfigMigration {
    public static final String LOCAL_FILE_NAME = "treechop-local.toml";
    public static final String LEGACY_COMMON_FILE_NAME = "treechop-common.toml";
    private static final Logger LOGGER = LogManager.getLogger("treechop");

    private ConfigMigration() {
    }

    public static void migrateLegacyCommonConfig(Path configDir) {
        Path legacy = configDir.resolve(LEGACY_COMMON_FILE_NAME);
        if (!Files.isRegularFile(legacy)) {
            return;
        }

        Path current = configDir.resolve(LOCAL_FILE_NAME);
        try {
            Files.createDirectories(configDir);
            if (Files.exists(current)) {
                Files.delete(legacy);
                LOGGER.info("Deleted leftover {} after finding {}", LEGACY_COMMON_FILE_NAME, LOCAL_FILE_NAME);
            } else {
                Files.move(legacy, current);
                LOGGER.info("Migrated {} to {}", LEGACY_COMMON_FILE_NAME, LOCAL_FILE_NAME);
            }
        } catch (IOException e) {
            LOGGER.error("Failed to migrate {} to {}", LEGACY_COMMON_FILE_NAME, LOCAL_FILE_NAME, e);
        }
    }
}
