package com.jellyrekt.goldstandard.economy;

import java.util.Optional;
import net.milkbowl.vault2.economy.Economy;
import org.bukkit.plugin.ServicesManager;

/**
 * Finds the VaultUnlocked economy provider and the currency GoldStandard uses with it. Call it,
 * and the {@link Economy} it returns, on the server thread.
 */
public final class EconomyLookup {

    private final ServicesManager services;
    private final String pluginName;
    private final Optional<String> configuredCurrency;

    public EconomyLookup(ServicesManager services, String pluginName, Optional<String> configuredCurrency) {
        this.services = services;
        this.pluginName = pluginName;
        this.configuredCurrency = configuredCurrency;
    }

    public Optional<Economy> economy() {
        return Optional.ofNullable(services.load(Economy.class));
    }

    public String currency(Economy economy) {
        return configuredCurrency.orElseGet(() -> economy.getDefaultCurrency(pluginName));
    }
}
