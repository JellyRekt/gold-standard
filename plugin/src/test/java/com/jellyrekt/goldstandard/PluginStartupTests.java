package com.jellyrekt.goldstandard;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PluginStartupTests {

    private Plugin plugin;
    private PluginManager pluginManager;
    private Logger logger;

    @BeforeEach
    void setUp() {
        plugin = mock(Plugin.class);
        pluginManager = mock(PluginManager.class);
        logger = mock(Logger.class);
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(pluginManager);
        when(plugin.getLogger()).thenReturn(logger);
    }

    @Test
    void successfulConstructionLeavesPluginEnabled() {
        new PluginStartup(plugin).run(() -> { });

        verify(pluginManager, never()).disablePlugin(any());
        verify(logger, never()).log(any(Level.class), anyString(), any(Throwable.class));
    }

    @Test
    void failedConstructionLogsReasonAndDisablesPlugin() {
        IllegalStateException failure = new IllegalStateException("no economy provider");

        new PluginStartup(plugin).run(() -> {
            throw failure;
        });

        verify(logger).log(eq(Level.SEVERE), anyString(), eq(failure));
        verify(pluginManager).disablePlugin(plugin);
    }
}
