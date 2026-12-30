package com.jellyrekt.goldstandard.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jellyrekt.storage.configuration.file.FileConfigurationProvider;
import com.jellyrekt.storage.configuration.file.yaml.StringYamlConfigurationProvider;
import java.util.Optional;
import org.bukkit.Material;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GoldStandardConfigTests {

    private FileConfigurationProvider provider;
    private GoldStandardConfig config;

    @BeforeEach
    void setUp() {
        provider = new StringYamlConfigurationProvider("commodity:\n  material: GOLD_INGOT\n");
        config = new GoldStandardConfig(provider);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "DIAMOND", "diamond", "Diamond", "minecraft:diamond", "minecraft:DIAMOND", "MINECRAFT:DIAMOND"})
    void readsTheCurrentMaterialInAnyCaseWithOrWithoutTheMinecraftPrefix(String name) {
        set("commodity.material", name);

        assertEquals(Material.DIAMOND, config.commodityMaterial());
    }

    @ParameterizedTest
    @ValueSource(strings = {"DIAMOND_SWORD", "SHULKER_BOX", "ANVIL", "BARRIER"})
    void acceptsAnyItem(String name) {
        set("commodity.material", name);

        assertEquals(Material.valueOf(name), config.commodityMaterial());
    }

    @ParameterizedTest
    @ValueSource(strings = {"GOLD_INGOTT", "", "WATER", "legacy_gold_ingot"})
    void rejectsAMaterialThatCannotWork(String name) {
        set("commodity.material", name);

        assertThrows(IllegalStateException.class, config::commodityMaterial);
    }

    @Test
    void rejectsAMissingMaterialEvenWhenADefaultExists() {
        set("commodity.material", null);
        provider.getFileConfiguration().addDefault("commodity.material", "GOLD_INGOT");

        assertThrows(IllegalStateException.class, config::commodityMaterial);
    }

    @Test
    void readsTheCurrentCurrency() {
        set("currency", "Gold");

        assertEquals(Optional.of("Gold"), config.currency());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void treatsABlankCurrencyAsLeftOut(String currency) {
        set("currency", currency);

        assertEquals(Optional.empty(), config.currency());
    }

    @Test
    void hasNoCurrencyWhenItIsLeftOut() {
        assertEquals(Optional.empty(), config.currency());
    }

    @Test
    void readsTheCurrentWorld() {
        set("world", "world_nether");

        assertEquals(Optional.of("world_nether"), config.world());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void treatsABlankWorldAsLeftOut(String world) {
        set("world", world);

        assertEquals(Optional.empty(), config.world());
    }

    @Test
    void hasNoWorldWhenItIsLeftOut() {
        assertEquals(Optional.empty(), config.world());
    }

    private void set(String key, String value) {
        provider.getFileConfiguration().set(key, value);
    }
}
