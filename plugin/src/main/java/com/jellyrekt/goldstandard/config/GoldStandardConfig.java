package com.jellyrekt.goldstandard.config;

import com.jellyrekt.goldstandard.commodity.MaterialSetting;
import com.jellyrekt.storage.configuration.file.FileConfigurationProvider;
import com.jellyrekt.storage.configuration.file.FileConfigurationStorage;
import java.util.Optional;
import org.bukkit.Material;

public final class GoldStandardConfig extends FileConfigurationStorage {

    private static final String MATERIAL_KEY = "commodity.material";
    private static final String CURRENCY_KEY = "currency";
    private static final String WORLD_KEY = "world";

    private static final MaterialSetting MATERIAL_SETTING = new MaterialSetting(
            MATERIAL_KEY, "Set it to the item behind the economy, such as GOLD_INGOT");

    public GoldStandardConfig(FileConfigurationProvider provider) {
        super(provider);
    }

    public Material commodityMaterial() {
        return MATERIAL_SETTING.material(getFileConfiguration().getString(MATERIAL_KEY, null));
    }

    public Optional<String> currency() {
        return setting(CURRENCY_KEY);
    }

    /**
     * The world every account is addressed in. Left out, each player's current world is used instead.
     */
    public Optional<String> world() {
        return setting(WORLD_KEY);
    }

    private Optional<String> setting(String key) {
        return Optional.ofNullable(getFileConfiguration().getString(key, null))
                .filter(value -> !value.isBlank());
    }
}
