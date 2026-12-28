package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.storage.configuration.file.yaml.StringYamlConfigurationProvider;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

class ConfiguredMaterialWarningTests {

    private StringYamlConfigurationProvider provider;
    private Logger logger;
    private ConfiguredMaterialWarning warning;

    @BeforeEach
    void setUp() {
        provider = new StringYamlConfigurationProvider("commodity:\n  material: GOLD_INGOT\n");
        logger = mock(Logger.class);
        warning = new ConfiguredMaterialWarning(Material.GOLD_INGOT, logger);
    }

    @Test
    void saysNothingWhenTheConfigNamesTheRecordedMaterial() {
        warning.accept(config());

        verify(logger, never()).warning(anyString());
    }

    @Test
    void namesBothMaterialsAndHowToChangeItWhenTheConfigNamesAnother() {
        configure("DIAMOND");

        warning.accept(config());

        String message = warned();
        assertTrue(message.contains("DIAMOND"), message);
        assertTrue(message.contains("GOLD_INGOT"), message);
        assertTrue(message.contains("state.yml"), message);
    }

    @ParameterizedTest
    @ValueSource(strings = {"GOLD_INGOTT", "WATER"})
    void warnsAboutAConfiguredMaterialThatCannotWorkWithoutRefusingToStart(String name) {
        configure(name);

        warning.accept(config());

        String message = warned();
        assertTrue(message.contains("GOLD_INGOT"), message);
    }

    @Test
    void warnsAboutAMissingConfiguredMaterial() {
        configure(null);

        warning.accept(config());

        assertTrue(warned().contains("GOLD_INGOT"));
    }

    private GoldStandardConfig config() {
        return new GoldStandardConfig(provider);
    }

    private void configure(String name) {
        provider.getFileConfiguration().set("commodity.material", name);
    }

    private String warned() {
        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(logger).warning(message.capture());
        return message.getValue();
    }
}
