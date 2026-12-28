package com.jellyrekt.goldstandard.commodity;

import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/**
 * What existing balances are redeemed for. The config supplies the starting value; once a material is
 * recorded, changing the config no longer changes what a balance is worth.
 */
public final class CurrentCommodity {

    private final GoldStandardConfig config;
    private final CommodityRecord record;

    private Material recorded;

    public CurrentCommodity(GoldStandardConfig config, Optional<Material> recorded, CommodityRecord record) {
        this.config = config;
        this.record = record;
        this.recorded = recorded.orElse(null);
    }

    public Commodity get() {
        return new Commodity(new ItemStack(material()));
    }

    /**
     * Records the configured material unless one is already recorded.
     *
     * @throws IllegalStateException if the record can't be written, leaving nothing recorded
     */
    public void record() {
        if (recorded != null) {
            return;
        }
        Material configured = config.commodityMaterial();
        record.write(configured);
        recorded = configured;
    }

    private Material material() {
        return recorded != null ? recorded : config.commodityMaterial();
    }
}
