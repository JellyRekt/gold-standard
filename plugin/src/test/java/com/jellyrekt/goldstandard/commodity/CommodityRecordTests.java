package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.bukkit.Material;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CommodityRecordTests {

    @TempDir
    private Path folder;

    private Path path;
    private CommodityRecord record;

    @BeforeEach
    void setUp() {
        path = folder.resolve("state.yml");
        record = new CommodityRecord(path.toFile());
    }

    @Test
    void recordsNothingWhenTheFileIsMissing() {
        assertEquals(Optional.empty(), record.read());
    }

    @Test
    void readsTheRecordedMaterial() throws IOException {
        Files.writeString(path, "commodity:\n  material: DIAMOND\n");

        assertEquals(Optional.of(Material.DIAMOND), record.read());
    }

    @Test
    void rejectsAFileItCannotRead() throws IOException {
        Files.createDirectory(path);

        assertThrows(IllegalStateException.class, record::read);
    }

    @Test
    void rejectsBrokenYaml() throws IOException {
        Files.writeString(path, "commodity:\n  material: [DIAMOND\n");

        assertThrows(IllegalStateException.class, record::read);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "commodity:\n  materail: DIAMOND\n"})
    void rejectsAFileWithoutAMaterial(String text) throws IOException {
        assertRejected(text);
    }

    @ParameterizedTest
    @ValueSource(strings = {"GOLD_INGOTT", "WATER", "legacy_gold_ingot"})
    void rejectsAMaterialThatCannotWork(String name) throws IOException {
        assertRejected(String.format("commodity:\n  material: %s\n", name));
    }

    private void assertRejected(String text) throws IOException {
        Files.writeString(path, text);

        assertThrows(IllegalStateException.class, record::read);
    }
}
