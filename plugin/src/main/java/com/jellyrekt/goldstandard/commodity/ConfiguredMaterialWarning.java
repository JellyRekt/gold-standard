package com.jellyrekt.goldstandard.commodity;

import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import java.util.function.Consumer;
import java.util.logging.Logger;
import org.bukkit.Material;

/**
 * The startup check for the configured material once one is recorded. The config no longer decides what
 * balances are redeemed for, so anything it says about the material is only worth a warning.
 */
public final class ConfiguredMaterialWarning implements Consumer<GoldStandardConfig> {

    private static final String WHAT_IS_USED =
            " %s is recorded in state.yml and existing balances are redeemed for it."
                    + " To change that deliberately, stop the server and delete state.yml.";

    private final Material recorded;
    private final Logger logger;

    public ConfiguredMaterialWarning(Material recorded, Logger logger) {
        this.recorded = recorded;
        this.logger = logger;
    }

    @Override
    public void accept(GoldStandardConfig config) {
        Material configured;
        try {
            configured = config.commodityMaterial();
        } catch (RuntimeException ex) {
            warn(ex.getMessage() + " It isn't used, though.");
            return;
        }
        if (configured != recorded) {
            warn(String.format("commodity.material is %s, but it isn't used.", configured.name()));
        }
    }

    private void warn(String aboutTheConfig) {
        logger.warning(aboutTheConfig + String.format(WHAT_IS_USED, recorded.name()));
    }
}
