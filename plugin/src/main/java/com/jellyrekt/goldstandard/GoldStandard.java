package com.jellyrekt.goldstandard;

import com.jellyrekt.goldstandard.economy.EconomyLookup;
import com.jellyrekt.goldstandard.economy.EconomyPresenceCheck;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;

public final class GoldStandard extends JavaPlugin {

    @Override
    public void onEnable() {
        new PluginStartup(this).run(this::buildObjectGraph);
    }

    private void buildObjectGraph() {
        EconomyLookup economyLookup = new EconomyLookup(getServer().getServicesManager(), getName(), Optional.empty());
        getServer().getPluginManager().registerEvents(new EconomyPresenceCheck(economyLookup, this), this);
    }
}
