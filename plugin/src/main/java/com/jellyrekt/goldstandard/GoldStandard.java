package com.jellyrekt.goldstandard;

import com.jellyrekt.goldstandard.commodity.CommodityRecord;
import com.jellyrekt.goldstandard.commodity.ConfiguredMaterialWarning;
import com.jellyrekt.goldstandard.config.ConfigFile;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import com.jellyrekt.goldstandard.economy.EconomyPresenceCheck;
import com.jellyrekt.goldstandard.economy.VaultUnlockedRequirement;
import java.io.File;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

public final class GoldStandard extends JavaPlugin {

    @Override
    public void onEnable() {
        new PluginStartup(this).run(this::buildObjectGraph);
    }

    private void buildObjectGraph() {
        new VaultUnlockedRequirement(this::isClassLoadable).check();
        Optional<Material> recorded = new CommodityRecord(new File(getDataFolder(), "state.yml")).read();
        registerEconomyPresenceCheck(loadConfig(recorded));
    }

    private boolean isClassLoadable(String name) {
        try {
            Class.forName(name, false, getClassLoader());
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    private GoldStandardConfig loadConfig(Optional<Material> recorded) {
        saveDefaultConfig();
        return new ConfigFile(new File(getDataFolder(), "config.yml")).load(configuredMaterialCheck(recorded));
    }

    /**
     * Without a record the configured material is the one balances will be redeemed for, so it has to be
     * usable. With one, the config isn't used and only deserves a warning.
     */
    private Consumer<GoldStandardConfig> configuredMaterialCheck(Optional<Material> recorded) {
        return recorded
                .<Consumer<GoldStandardConfig>>map(material -> new ConfiguredMaterialWarning(material, getLogger()))
                .orElse(GoldStandardConfig::commodityMaterial);
    }

    private void registerEconomyPresenceCheck(GoldStandardConfig config) {
        EconomyLookup economyLookup =
                new EconomyLookup(getServer().getServicesManager(), getName(), config);
        getServer().getPluginManager().registerEvents(new EconomyPresenceCheck(economyLookup, this), this);
    }
}
