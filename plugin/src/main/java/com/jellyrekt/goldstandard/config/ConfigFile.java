package com.jellyrekt.goldstandard.config;

import com.jellyrekt.configuration.migration.ConfigMigrator;
import com.jellyrekt.storage.configuration.file.FileConfigurationProvider;
import com.jellyrekt.storage.configuration.file.yaml.YamlConfigurationProvider;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;
import org.bukkit.configuration.Configuration;
import org.bukkit.configuration.InvalidConfigurationException;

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
     * Reads and migrates the file, then hands the result to the check, which rejects an unusable file by
     * throwing. The file is saved only when a migration ran and the check accepted the result, because
     * saving loses the administrator's comments on older servers.
     */
    public GoldStandardConfig load(Consumer<GoldStandardConfig> check) {
        FileConfigurationProvider provider = read();
        boolean migrated = migrate(provider.getFileConfiguration());
        GoldStandardConfig config = new GoldStandardConfig(provider);
        check.accept(config);
        if (migrated) {
            save(provider);
        }
        return config;
    }

    private FileConfigurationProvider read() {
        try {
            return new YamlConfigurationProvider(file.getParentFile(), file.getName());
        } catch (InvalidConfigurationException ex) {
            throw new IllegalStateException(String.format("%s isn't valid YAML", file), ex);
        } catch (IOException ex) {
            throw new UncheckedIOException(String.format("%s can't be read", file), ex);
        }
    }

    private boolean migrate(Configuration configuration) {
        int versionBefore = configuration.getInt(VERSION_KEY);
        MIGRATOR.migrate(configuration);
        return configuration.getInt(VERSION_KEY) != versionBefore;
    }

    private void save(FileConfigurationProvider provider) {
        try {
            provider.save();
        } catch (IOException ex) {
            throw new UncheckedIOException(String.format("%s can't be saved after its migration", file), ex);
        }
    }
}
