package ht.treechop.common.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigMigrationTest {
    @TempDir
    Path configDir;

    @Test
    void migratesLegacyCommonConfigAndDeletesIt() throws Exception {
        Path legacy = configDir.resolve(ConfigMigration.LEGACY_COMMON_FILE_NAME);
        Files.writeString(legacy, "enabled = false\n");

        ConfigMigration.migrateLegacyCommonConfig(configDir);

        Path current = configDir.resolve(ConfigMigration.LOCAL_FILE_NAME);
        assertTrue(Files.isRegularFile(current));
        assertEquals("enabled = false\n", Files.readString(current));
        assertFalse(Files.exists(legacy));
    }

    @Test
    void keepsExistingLocalConfigAndDeletesLegacyFile() throws Exception {
        Path legacy = configDir.resolve(ConfigMigration.LEGACY_COMMON_FILE_NAME);
        Path current = configDir.resolve(ConfigMigration.LOCAL_FILE_NAME);
        Files.writeString(legacy, "enabled = false\n");
        Files.writeString(current, "enabled = true\n");

        ConfigMigration.migrateLegacyCommonConfig(configDir);

        assertEquals("enabled = true\n", Files.readString(current));
        assertFalse(Files.exists(legacy));
    }

    @Test
    void doesNothingWhenLegacyConfigIsMissing() throws Exception {
        ConfigMigration.migrateLegacyCommonConfig(configDir);

        assertFalse(Files.exists(configDir.resolve(ConfigMigration.LOCAL_FILE_NAME)));
        assertFalse(Files.exists(configDir.resolve(ConfigMigration.LEGACY_COMMON_FILE_NAME)));
    }
}
