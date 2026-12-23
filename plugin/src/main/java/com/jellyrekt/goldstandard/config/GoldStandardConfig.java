package com.jellyrekt.goldstandard.config;

import java.util.Locale;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.configuration.Configuration;

public final class GoldStandardConfig {

    private static final String MATERIAL_KEY = "commodity.material";
    private static final String CURRENCY_KEY = "currency";

    private final Material commodityMaterial;
    private final Optional<String> currency;

    public GoldStandardConfig(Configuration configuration) {
        this.commodityMaterial = readCommodityMaterial(configuration);
        this.currency = readCurrency(configuration);
    }

    public Material commodityMaterial() {
        return commodityMaterial;
    }

    public Optional<String> currency() {
        return currency;
    }

    private static Material readCommodityMaterial(Configuration configuration) {
        String name = configuration.getString(MATERIAL_KEY, null);
        if (name == null) {
            throw new IllegalStateException(String.format(
                    "%s is missing. Set it to the item behind the economy, such as GOLD_INGOT", MATERIAL_KEY));
        }
        Material material = Material.matchMaterial(name.toLowerCase(Locale.ROOT));
        if (material == null) {
            throw invalidMaterial(name, "this server version has no material with that name");
        }
        if (material.isLegacy()) {
            throw invalidMaterial(name, "that is a legacy material. Use its current name");
        }
        if (!material.isItem()) {
            throw invalidMaterial(name, "that isn't an item");
        }
        return material;
    }

    private static IllegalStateException invalidMaterial(String name, String reason) {
        return new IllegalStateException(String.format("%s is '%s', but %s", MATERIAL_KEY, name, reason));
    }

    private static Optional<String> readCurrency(Configuration configuration) {
        return Optional.ofNullable(configuration.getString(CURRENCY_KEY, null))
                .filter(currency -> !currency.isBlank());
    }
}
