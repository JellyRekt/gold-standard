package com.jellyrekt.goldstandard.config;

import com.jellyrekt.goldstandard.commodity.MaterialSetting;
import com.jellyrekt.storage.configuration.file.FileConfigurationProvider;
import com.jellyrekt.storage.configuration.file.FileConfigurationStorage;
import java.util.Optional;
import org.bukkit.Material;

public final class GoldStandardConfig extends FileConfigurationStorage {

    private static final String MATERIAL_KEY = "commodity.material";
    private static final String CURRENCY_KEY = "currency";

    private static final MaterialSetting MATERIAL_SETTING = new MaterialSetting(
            MATERIAL_KEY, "Set it to the item behind the economy, such as GOLD_INGOT");

    public GoldStandardConfig(FileConfigurationProvider provider) {
        super(provider);
    }

    void validate() {
        commodityMaterial();
    }

    public Material commodityMaterial() {
        return MATERIAL_SETTING.material(getFileConfiguration().getString(MATERIAL_KEY, null));
    }

    public Optional<String> currency() {
        return Optional.ofNullable(getFileConfiguration().getString(CURRENCY_KEY, null))
                .filter(currency -> !currency.isBlank());
    }
}
