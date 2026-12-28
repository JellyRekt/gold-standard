package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.storage.configuration.file.yaml.StringYamlConfigurationProvider;
import java.nio.file.Path;
import java.util.Optional;
import org.bukkit.Material;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CurrentCommodityTests {

    @TempDir
    private Path folder;

    private StringYamlConfigurationProvider provider;
    private GoldStandardConfig config;
    private CommodityRecord record;

    @BeforeEach
    void setUp() {
        provider = new StringYamlConfigurationProvider("commodity:\n  material: GOLD_INGOT\n");
        config = new GoldStandardConfig(provider);
        record = new CommodityRecord(folder.resolve("state.yml").toFile());
    }

    @Test
    void usesTheConfiguredMaterialWhileNothingIsRecorded() {
        CurrentCommodity current = withNothingRecorded();

        assertIs(Material.GOLD_INGOT, current);
    }

    @Test
    void followsTheConfigWhileNothingIsRecorded() {
        CurrentCommodity current = withNothingRecorded();
        configure("DIAMOND");

        assertIs(Material.DIAMOND, current);
    }

    @Test
    void usesTheRecordedMaterialWhenOneIsRecorded() {
        CurrentCommodity current = withRecorded(Material.DIAMOND);

        assertIs(Material.DIAMOND, current);
    }

    @Test
    void recordsTheConfiguredMaterialAndKeepsUsingIt() {
        CurrentCommodity current = withNothingRecorded();

        current.record();
        configure("DIAMOND");

        assertEquals(Optional.of(Material.GOLD_INGOT), record.read());
        assertIs(Material.GOLD_INGOT, current);
    }

    @Test
    void leavesAnExistingRecordAlone() {
        record.write(Material.DIAMOND);
        CurrentCommodity current = withRecorded(Material.DIAMOND);

        current.record();

        assertEquals(Optional.of(Material.DIAMOND), record.read());
        assertIs(Material.DIAMOND, current);
    }

    @Test
    void recordsNothingWhenTheRecordCannotBeWritten() {
        CommodityRecord unwritable =
                new CommodityRecord(folder.resolve("missing").resolve("state.yml").toFile());
        CurrentCommodity current = new CurrentCommodity(config, Optional.empty(), unwritable);

        assertThrows(IllegalStateException.class, current::record);

        configure("DIAMOND");
        assertIs(Material.DIAMOND, current);
    }

    private CurrentCommodity withNothingRecorded() {
        return new CurrentCommodity(config, Optional.empty(), record);
    }

    private CurrentCommodity withRecorded(Material material) {
        return new CurrentCommodity(config, Optional.of(material), record);
    }

    private void configure(String name) {
        provider.getFileConfiguration().set("commodity.material", name);
    }

    // Comparing two stacks needs a running server's item factory, so the material stands for the commodity.
    private void assertIs(Material material, CurrentCommodity current) {
        assertEquals(material, current.get().stack(1).getType());
    }
}
