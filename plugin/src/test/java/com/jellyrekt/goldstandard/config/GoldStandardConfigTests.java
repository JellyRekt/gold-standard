package com.jellyrekt.goldstandard.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GoldStandardConfigTests {

    @ParameterizedTest
    @ValueSource(strings = {
            "DIAMOND", "diamond", "Diamond", "minecraft:diamond", "minecraft:DIAMOND", "MINECRAFT:DIAMOND"})
    void acceptsAMaterialInAnyCaseWithOrWithoutTheMinecraftPrefix(String name) {
        assertEquals(Material.DIAMOND, withMaterial(name).commodityMaterial());
    }

    @ParameterizedTest
    @ValueSource(strings = {"DIAMOND_SWORD", "SHULKER_BOX", "ANVIL", "BARRIER"})
    void acceptsAnyItem(String name) {
        assertEquals(Material.valueOf(name), withMaterial(name).commodityMaterial());
    }

    @ParameterizedTest
    @CsvSource({
            "GOLD_INGOTT, no material with that name",
            "'', no material with that name",
            "WATER, isn't an item",
            "legacy_gold_ingot, legacy material"})
    void rejectsAMaterialThatCannotWorkNamingTheKeyTheValueAndTheReason(String name, String reason) {
        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> withMaterial(name));

        assertTrue(failure.getMessage().contains("commodity.material is '" + name + "'"), failure.getMessage());
        assertTrue(failure.getMessage().contains(reason), failure.getMessage());
    }

    @Test
    void rejectsAMissingMaterialEvenWhenADefaultExists() {
        YamlConfiguration configuration = new YamlConfiguration();
        configuration.addDefault("commodity.material", "GOLD_INGOT");

        IllegalStateException failure =
                assertThrows(IllegalStateException.class, () -> new GoldStandardConfig(configuration));

        assertTrue(failure.getMessage().contains("commodity.material is missing"), failure.getMessage());
    }

    @Test
    void readsTheConfiguredCurrency() {
        assertEquals(Optional.of("Gold"), withCurrency("Gold").currency());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void treatsABlankCurrencyAsLeftOut(String currency) {
        assertEquals(Optional.empty(), withCurrency(currency).currency());
    }

    @Test
    void hasNoCurrencyWhenItIsLeftOut() {
        assertEquals(Optional.empty(), withMaterial("GOLD_INGOT").currency());
    }

    private GoldStandardConfig withMaterial(String name) {
        YamlConfiguration configuration = new YamlConfiguration();
        configuration.set("commodity.material", name);
        return new GoldStandardConfig(configuration);
    }

    private GoldStandardConfig withCurrency(String currency) {
        YamlConfiguration configuration = new YamlConfiguration();
        configuration.set("commodity.material", "GOLD_INGOT");
        configuration.set("currency", currency);
        return new GoldStandardConfig(configuration);
    }
}
