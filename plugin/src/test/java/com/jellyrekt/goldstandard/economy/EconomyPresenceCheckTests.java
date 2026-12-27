package com.jellyrekt.goldstandard.economy;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.storage.configuration.file.FileConfigurationProvider;
import com.jellyrekt.storage.configuration.file.yaml.StringYamlConfigurationProvider;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.milkbowl.vault2.economy.Economy;
import org.bukkit.Server;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EconomyPresenceCheckTests {

    private Plugin plugin;
    private PluginManager pluginManager;
    private ServicesManager services;
    private FileConfigurationProvider configuration;
    private Logger logger;
    private EconomyPresenceCheck check;

    @BeforeEach
    void setUp() {
        plugin = mock(Plugin.class);
        pluginManager = mock(PluginManager.class);
        services = mock(ServicesManager.class);
        configuration = new StringYamlConfigurationProvider("");
        logger = mock(Logger.class);
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(pluginManager);
        when(plugin.getLogger()).thenReturn(logger);
        EconomyLookup lookup = new EconomyLookup(services, "GoldStandard", new GoldStandardConfig(configuration));
        check = new EconomyPresenceCheck(lookup, plugin);
    }

    @Test
    void leavesThePluginEnabledWhenAProviderIsRegistered() {
        when(services.load(Economy.class)).thenReturn(mock(Economy.class));

        check.onServerLoad(new ServerLoadEvent(ServerLoadEvent.LoadType.STARTUP));

        verify(pluginManager, never()).disablePlugin(any());
        verify(logger, never()).log(any(Level.class), anyString());
    }

    @Test
    void warnsButStaysEnabledWhenTheConfiguredCurrencyIsMissing() {
        Economy economy = mock(Economy.class);
        when(economy.hasCurrency("Gold")).thenReturn(false);
        when(services.load(Economy.class)).thenReturn(economy);
        configuration.getFileConfiguration().set("currency", "Gold");

        check.onServerLoad(new ServerLoadEvent(ServerLoadEvent.LoadType.STARTUP));

        verify(logger).log(eq(Level.WARNING), argThat((String message) -> message.contains("Gold")));
        verify(pluginManager, never()).disablePlugin(any());
    }

    @Test
    void staysQuietWhenTheConfiguredCurrencyExists() {
        Economy economy = mock(Economy.class);
        when(economy.hasCurrency("Gold")).thenReturn(true);
        when(services.load(Economy.class)).thenReturn(economy);
        configuration.getFileConfiguration().set("currency", "Gold");

        check.onServerLoad(new ServerLoadEvent(ServerLoadEvent.LoadType.STARTUP));

        verify(logger, never()).log(any(Level.class), anyString());
        verify(pluginManager, never()).disablePlugin(any());
    }

    @Test
    void logsTheMissingProviderAndDisablesThePluginWithoutOne() {
        check.onServerLoad(new ServerLoadEvent(ServerLoadEvent.LoadType.STARTUP));

        verify(logger).log(eq(Level.SEVERE),
                argThat((String message) -> message.contains("VaultUnlocked") && message.contains("economy provider")));
        verify(pluginManager).disablePlugin(plugin);
    }
}
