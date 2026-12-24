package ht.treechop.common.config;

import ht.treechop.TreeChop;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// Very simple config migration

public final class ConfigFiles {
    public static final String LOCAL = "treechop-local.toml";
    public static final String LEGACY_COMMON = "treechop-common.toml";

    public static void migrateLegacyCommon(Path configDir) {
        Path current = configDir.resolve(LOCAL);
        Path legacy = configDir.resolve(LEGACY_COMMON);
        if (!Files.isRegularFile(legacy)) {
            return;
        }

        try {
            boolean takeLegacy = !Files.isRegularFile(current)
                    || Files.getLastModifiedTime(legacy).compareTo(Files.getLastModifiedTime(current)) > 0;
            if (takeLegacy) {
                Files.copy(legacy, current, StandardCopyOption.REPLACE_EXISTING);
                TreeChop.LOGGER.info("Migrated config from {} to {}", LEGACY_COMMON, LOCAL);
            }
            Files.deleteIfExists(legacy);
        } catch (IOException e) {
            TreeChop.LOGGER.warn("Could not migrate {} to {}", LEGACY_COMMON, LOCAL, e);
        }
    }
}
