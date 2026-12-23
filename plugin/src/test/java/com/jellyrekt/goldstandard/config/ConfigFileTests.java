package com.jellyrekt.goldstandard.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileTests {

    @TempDir
    private Path folder;

    private Path path;

    @BeforeEach
    void setUp() {
        path = folder.resolve("config.yml");
    }

    @Test
    void leavesACurrentFileUntouched() throws IOException {
        String text = "# My notes\nconfig-version: 1\n\ncommodity:\n  # Shiny\n  material:   DIAMOND\n";
        Files.writeString(path, text);

        GoldStandardConfig config = load();

        assertEquals(Material.DIAMOND, config.commodityMaterial());
        assertEquals(text, Files.readString(path));
    }

    @Test
    void savesAMigratedFileKeepingItsSettings() throws Exception {
        String text = "commodity:\n  material: DIAMOND\ncurrency: Gems\n";
        Files.writeString(path, text);

        load();

        assertNotEquals(text, Files.readString(path));
        YamlConfiguration saved = new YamlConfiguration();
        saved.load(path.toFile());
        assertEquals("DIAMOND", saved.getString("commodity.material"));
        assertEquals("Gems", saved.getString("currency"));
    }

    @Test
    void reportsAMistypedMaterialKeyInAFileWithoutAVersion() throws IOException {
        assertRejectedUntouched("commodity:\n  materail: DIAMOND\n", "commodity.material is missing");
    }

    @Test
    void rejectsAFileThatIsNotValidYaml() throws IOException {
        assertRejectedUntouched("commodity:\n\tmaterial: DIAMOND\n", "config.yml isn't valid YAML");
    }

    @Test
    void leavesAFileTheMigratorRefusesUntouched() throws IOException {
        String text = "config-version: 2\ncommodity:\n  material: DIAMOND\n";
        Files.writeString(path, text);

        assertThrows(IllegalStateException.class, this::load);

        assertEquals(text, Files.readString(path));
    }

    @Test
    void shipsAFileThatIsCurrentAndUsesGoldIngotsAndTheProvidersDefaultCurrency() throws IOException {
        String shipped = shippedFile();
        Files.writeString(path, shipped);

        GoldStandardConfig config = load();

        assertEquals(Material.GOLD_INGOT, config.commodityMaterial());
        assertEquals(Optional.empty(), config.currency());
        assertEquals(shipped, Files.readString(path));
    }

    private String shippedFile() throws IOException {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("config.yml")) {
            assertNotNull(stream, "config.yml isn't shipped");
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void assertRejectedUntouched(String text, String reason) throws IOException {
        Files.writeString(path, text);

        IllegalStateException failure = assertThrows(IllegalStateException.class, this::load);

        assertTrue(failure.getMessage().contains(reason), failure.getMessage());
        assertEquals(text, Files.readString(path));
    }

    private GoldStandardConfig load() {
        return new ConfigFile(path.toFile()).load();
    }
}
