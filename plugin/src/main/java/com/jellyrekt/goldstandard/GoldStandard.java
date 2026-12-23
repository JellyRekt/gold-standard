package com.jellyrekt.goldstandard;

import com.jellyrekt.goldstandard.economy.EconomyLookup;
import com.jellyrekt.goldstandard.economy.EconomyPresenceCheck;
import com.jellyrekt.goldstandard.economy.VaultUnlockedRequirement;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;

public final class GoldStandard extends JavaPlugin {

    @Override
    public void onEnable() {
        new PluginStartup(this).run(this::buildObjectGraph);
    }

    private void buildObjectGraph() {
        new VaultUnlockedRequirement(this::isClassLoadable).check();
        registerEconomyPresenceCheck();
    }

    private boolean isClassLoadable(String name) {
        try {
            Class.forName(name, false, getClassLoader());
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    private void registerEconomyPresenceCheck() {
        EconomyLookup economyLookup = new EconomyLookup(getServer().getServicesManager(), getName(), Optional.empty());
        getServer().getPluginManager().registerEvents(new EconomyPresenceCheck(economyLookup, this), this);
    }
}
