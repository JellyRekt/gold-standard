package com.jellyrekt.goldstandard.config;

import com.jellyrekt.storage.configuration.file.FileConfigurationProvider;
import com.jellyrekt.storage.configuration.file.FileConfigurationStorage;
import java.util.Locale;
import java.util.Optional;
import org.bukkit.Material;

public final class GoldStandardConfig extends FileConfigurationStorage {

    private static final String MATERIAL_KEY = "commodity.material";
    private static final String CURRENCY_KEY = "currency";

    public GoldStandardConfig(FileConfigurationProvider provider) {
        super(provider);
    }

    void validate() {
        commodityMaterial();
    }

    public Material commodityMaterial() {
        String name = getFileConfiguration().getString(MATERIAL_KEY, null);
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

    public Optional<String> currency() {
        return Optional.ofNullable(getFileConfiguration().getString(CURRENCY_KEY, null))
                .filter(currency -> !currency.isBlank());
    }

    private static IllegalStateException invalidMaterial(String name, String reason) {
        return new IllegalStateException(String.format("%s is '%s', but %s", MATERIAL_KEY, name, reason));
    }
}
