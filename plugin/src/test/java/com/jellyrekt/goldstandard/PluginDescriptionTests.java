package com.jellyrekt.goldstandard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

class PluginDescriptionTests {

    @Test
    void mainClassIsTheGoldStandardPlugin() throws Exception {
        PluginDescriptionFile description = loadDescription();

        Class<?> mainClass = Class.forName(description.getMain());

        assertTrue(JavaPlugin.class.isAssignableFrom(mainClass));
        assertEquals("GoldStandard", description.getName());
        assertEquals("1.16", description.getAPIVersion());
    }

    private PluginDescriptionFile loadDescription() throws Exception {
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream("plugin.yml")) {
            return new PluginDescriptionFile(stream);
        }
    }
}
