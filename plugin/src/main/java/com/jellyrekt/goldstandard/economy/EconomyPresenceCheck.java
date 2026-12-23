package com.jellyrekt.goldstandard.economy;

import java.util.logging.Level;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.Plugin;

public final class EconomyPresenceCheck implements Listener {

    private final EconomyLookup economyLookup;
    private final Plugin plugin;

    public EconomyPresenceCheck(EconomyLookup economyLookup, Plugin plugin) {
        this.economyLookup = economyLookup;
        this.plugin = plugin;
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        if (economyLookup.economy().isPresent()) {
            return;
        }
        plugin.getLogger().log(Level.SEVERE, String.format(
                "No economy provider is registered with VaultUnlocked. Install an economy plugin that "
                        + "supports VaultUnlocked. %s will be disabled", plugin.getName()));
        plugin.getServer().getPluginManager().disablePlugin(plugin);
    }
}
