package com.jellyrekt.goldstandard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jellyrekt.goldstandard.deposit.DepositCommandRegistrar;
import com.jellyrekt.goldstandard.withdraw.WithdrawCommandRegistrar;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

/**
 * Stands in for a server load test until GoldStandard has one: moving or renaming the main class
 * does not update {@code plugin.yml}, and nothing else fails before a server tries to load the jar.
 * Delete this once an integration test loads the plugin on a real server.
 */
class PluginDescriptionTests {

    @Test
    void mainClassIsAPlugin() throws Exception {
        PluginDescriptionFile description = loadDescription();

        Class<?> mainClass = Class.forName(description.getMain());

        assertTrue(JavaPlugin.class.isAssignableFrom(mainClass));
    }

    @Test
    void declaresTheDepositPermissionItGrantsByDefault() throws Exception {
        YamlConfiguration description = loadYaml();

        assertEquals(
                true,
                description.get("permissions." + DepositCommandRegistrar.PERMISSION + ".default"));
    }

    @Test
    void declaresTheWithdrawPermissionItGrantsByDefault() throws Exception {
        YamlConfiguration description = loadYaml();

        assertEquals(
                true,
                description.get("permissions." + WithdrawCommandRegistrar.PERMISSION + ".default"));
    }

    private YamlConfiguration loadYaml() throws Exception {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("plugin.yml")) {
            return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
    }

    private PluginDescriptionFile loadDescription() throws Exception {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("plugin.yml")) {
            return new PluginDescriptionFile(stream);
        }
    }
}
