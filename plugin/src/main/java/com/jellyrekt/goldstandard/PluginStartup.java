package com.jellyrekt.goldstandard;

import java.util.logging.Level;
import org.bukkit.plugin.Plugin;

final class PluginStartup {

    private final Plugin plugin;

    PluginStartup(Plugin plugin) {
        this.plugin = plugin;
    }

    void run(Runnable buildObjectGraph) {
        try {
            buildObjectGraph.run();
        } catch (RuntimeException ex) {
            plugin.getLogger().log(Level.SEVERE,
                    String.format("%s failed to start and will be disabled", plugin.getName()), ex);
            plugin.getServer().getPluginManager().disablePlugin(plugin);
        }
    }
}
