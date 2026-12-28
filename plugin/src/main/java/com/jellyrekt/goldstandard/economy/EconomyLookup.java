package com.jellyrekt.goldstandard.economy;

import com.jellyrekt.goldstandard.config.GoldStandardConfig;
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
    private final GoldStandardConfig config;

    public EconomyLookup(ServicesManager services, String pluginName, GoldStandardConfig config) {
        this.services = services;
        this.pluginName = pluginName;
        this.config = config;
    }

    public String pluginName() {
        return pluginName;
    }

    public Optional<Economy> economy() {
        return Optional.ofNullable(services.load(Economy.class));
    }

    public Optional<String> configuredCurrency() {
        return config.currency();
    }

    /**
     * Returns the configured currency if the provider has it, or the provider's default for GoldStandard
     * when none is configured. A configured currency the provider lacks gives nothing, never the default,
     * so GoldStandard doesn't handle a currency the administrator didn't choose.
     */
    public Optional<String> currency(Economy economy) {
        Optional<String> configuredCurrency = configuredCurrency();
        if (configuredCurrency.isPresent()) {
            return configuredCurrency.filter(economy::hasCurrency);
        }
        return Optional.of(economy.getDefaultCurrency(pluginName));
    }
}
