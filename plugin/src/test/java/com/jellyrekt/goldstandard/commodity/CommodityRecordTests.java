package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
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

    @Test
    void writesARecordItReadsBack() {
        record.write(Material.DIAMOND);

        assertEquals(Optional.of(Material.DIAMOND), record.read());
    }

    @Test
    void writesTheRecordUnderACommentWarningAgainstChangingIt() throws IOException {
        record.write(Material.DIAMOND);

        String text = Files.readString(path);
        assertEquals("# Written by GoldStandard. This is not a configuration file.\n"
                + "# It records what existing balances can be redeemed for. Changing or removing it\n"
                + "# changes the value of every player's balance. Back it up with your balances.\n"
                + "commodity:\n"
                + "  material: DIAMOND\n", text);
    }

    @Test
    void recordsNothingWhenTheRecordCannotBeWritten() {
        CommodityRecord unwritable =
                new CommodityRecord(folder.resolve("missing").resolve("state.yml").toFile());

        assertThrows(IllegalStateException.class, () -> unwritable.write(Material.DIAMOND));

        assertEquals(Optional.empty(), unwritable.read());
    }

    @Test
    void leavesNoHalfWrittenFileBehindWhenTheRecordCannotBeMovedIntoPlace() throws IOException {
        Files.createDirectory(path);
        Files.writeString(path.resolve("in the way"), "");

        assertThrows(IllegalStateException.class, () -> record.write(Material.DIAMOND));

        assertEquals(List.of("state.yml"), fileNames());
    }

    private List<String> fileNames() throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(Path::getFileName).map(Path::toString).sorted().toList();
        }
    }

    private void assertRejected(String text) throws IOException {
        Files.writeString(path, text);

        assertThrows(IllegalStateException.class, record::read);
    }
}
