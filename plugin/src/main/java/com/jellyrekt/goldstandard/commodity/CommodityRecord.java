package com.jellyrekt.goldstandard.commodity;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * GoldStandard's record of what existing balances can be redeemed for. It reads the file itself rather
 * than through a configuration provider, because a provider creates a missing file, and an empty record
 * is an unusable one.
 */
public final class CommodityRecord {

    private static final String MATERIAL_KEY = "commodity.material";

    private static final String TEMPLATE = "# Written by GoldStandard. This is not a configuration file.\n"
            + "# It records what existing balances can be redeemed for. Changing or removing it\n"
            + "# changes the value of every player's balance. Back it up with your balances.\n"
            + "commodity:\n"
            + "  material: %s\n";

    private static final MaterialSetting MATERIAL_SETTING = new MaterialSetting(
            MATERIAL_KEY + " in state.yml",
            "That is what existing balances are redeemed for, so set it to the item's current name."
                    + " Deleting the file changes the value of every balance");

    private final File file;

    public CommodityRecord(File file) {
        this.file = file;
    }

    /**
     * @return the recorded material, or empty when nothing is recorded yet
     * @throws IllegalStateException if the file is there but can't be used
     */
    public Optional<Material> read() {
        if (!file.exists()) {
            return Optional.empty();
        }
        return Optional.of(MATERIAL_SETTING.material(load().getString(MATERIAL_KEY, null)));
    }

    /**
     * Writes a temporary file and moves it into place, so a crash or a full disk can't leave a
     * half-written record behind, which would stop GoldStandard from starting.
     *
     * @throws IllegalStateException if the record can't be written
     */
    public void write(Material material) {
        Path target = file.toPath();
        Path temporary = target.resolveSibling(file.getName() + ".new");
        try {
            Files.writeString(temporary, String.format(TEMPLATE, material.name()));
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            deleteQuietly(temporary);
            throw new IllegalStateException(String.format("%s can't be written", file), ex);
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ex) {
            // Nothing can be done about it here, and the write's own failure is the one worth reporting.
        }
    }

    private YamlConfiguration load() {
        YamlConfiguration configuration = new YamlConfiguration();
        try {
            configuration.load(file);
        } catch (InvalidConfigurationException ex) {
            throw new IllegalStateException(String.format("%s isn't valid YAML", file), ex);
        } catch (IOException ex) {
            throw new IllegalStateException(String.format("%s can't be read", file), ex);
        }
        return configuration;
    }
}
