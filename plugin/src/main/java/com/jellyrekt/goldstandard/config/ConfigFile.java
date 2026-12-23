package com.jellyrekt.goldstandard.config;

import com.jellyrekt.configuration.migration.ConfigMigrator;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

public final class ConfigFile {

    private static final String VERSION_KEY = "config-version";

    // Version 1 writes no default material: that would turn a mistyped key into gold without a word.
    private static final ConfigMigrator MIGRATOR = ConfigMigrator.builder(VERSION_KEY)
            .addNext(configuration -> { })
            .build();

    private final File file;

    public ConfigFile(File file) {
        this.file = file;
    }

    /**
     * Reads, migrates and validates the file. It is saved only when a migration ran and the result is
     * valid, because saving loses the administrator's comments on older servers.
     */
    public GoldStandardConfig load() {
        YamlConfiguration configuration = read();
        boolean migrated = migrate(configuration);
        GoldStandardConfig config = new GoldStandardConfig(configuration);
        if (migrated) {
            save(configuration);
        }
        return config;
    }

    // JavaPlugin.getConfig() logs a parse error and returns an empty config, which would hide the error.
    private YamlConfiguration read() {
        YamlConfiguration configuration = new YamlConfiguration();
        try {
            configuration.load(file);
        } catch (InvalidConfigurationException ex) {
            throw new IllegalStateException(String.format("%s isn't valid YAML", file), ex);
        } catch (IOException ex) {
            throw new UncheckedIOException(String.format("%s can't be read", file), ex);
        }
        return configuration;
    }

    private boolean migrate(YamlConfiguration configuration) {
        int versionBefore = configuration.getInt(VERSION_KEY);
        MIGRATOR.migrate(configuration);
        return configuration.getInt(VERSION_KEY) != versionBefore;
    }

    private void save(YamlConfiguration configuration) {
        try {
            configuration.save(file);
        } catch (IOException ex) {
            throw new UncheckedIOException(String.format("%s can't be saved after its migration", file), ex);
        }
    }
}
