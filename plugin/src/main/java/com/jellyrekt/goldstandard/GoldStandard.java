package com.jellyrekt.goldstandard;

import org.bukkit.plugin.java.JavaPlugin;

public final class GoldStandard extends JavaPlugin {

    @Override
    public void onEnable() {
        new PluginStartup(this).run(this::buildObjectGraph);
    }

    private void buildObjectGraph() {
    }
}
