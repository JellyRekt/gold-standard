package com.jellyrekt.goldstandard.economy;

import java.util.Optional;
import java.util.logging.Level;
import net.milkbowl.vault2.economy.Economy;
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
        Optional<Economy> economy = economyLookup.economy();
        if (economy.isPresent()) {
            warnIfTheConfiguredCurrencyIsMissing(economy.get());
            return;
        }
        plugin.getLogger().log(Level.SEVERE, String.format(
                "No economy provider is registered with VaultUnlocked. Install an economy plugin that "
                        + "supports VaultUnlocked. %s will be disabled", plugin.getName()));
        plugin.getServer().getPluginManager().disablePlugin(plugin);
    }

    private void warnIfTheConfiguredCurrencyIsMissing(Economy economy) {
        economyLookup.configuredCurrency()
                .filter(currency -> economyLookup.currency(economy).isEmpty())
                .ifPresent(currency -> plugin.getLogger().log(Level.WARNING, String.format(
                        "The economy provider has no currency named '%s'. %s's operations will fail until "
                                + "it does, or until the currency setting is changed", currency, plugin.getName())));
    }
}
