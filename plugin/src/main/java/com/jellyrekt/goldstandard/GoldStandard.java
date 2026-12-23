package com.jellyrekt.goldstandard;

import com.jellyrekt.goldstandard.config.ConfigFile;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import com.jellyrekt.goldstandard.economy.EconomyPresenceCheck;
import com.jellyrekt.goldstandard.economy.VaultUnlockedRequirement;
import java.io.File;
import org.bukkit.plugin.java.JavaPlugin;

public final class GoldStandard extends JavaPlugin {

    @Override
    public void onEnable() {
        new PluginStartup(this).run(this::buildObjectGraph);
    }

    private void buildObjectGraph() {
        new VaultUnlockedRequirement(this::isClassLoadable).check();
        registerEconomyPresenceCheck(loadConfig());
    }

    private boolean isClassLoadable(String name) {
        try {
            Class.forName(name, false, getClassLoader());
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    private GoldStandardConfig loadConfig() {
        saveDefaultConfig();
        return new ConfigFile(new File(getDataFolder(), "config.yml")).load();
    }

    private void registerEconomyPresenceCheck(GoldStandardConfig config) {
        EconomyLookup economyLookup =
                new EconomyLookup(getServer().getServicesManager(), getName(), config.currency());
        getServer().getPluginManager().registerEvents(new EconomyPresenceCheck(economyLookup, this), this);
    }
}
