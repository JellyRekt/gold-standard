package com.jellyrekt.goldstandard;

import com.jellyrekt.goldstandard.commands.CommandManagerFactory;
import com.jellyrekt.goldstandard.commodity.CommodityInventoryOperator;
import com.jellyrekt.goldstandard.commodity.CommodityRecord;
import com.jellyrekt.goldstandard.commodity.CurrentCommodity;
import com.jellyrekt.goldstandard.commodity.ConfiguredMaterialWarning;
import com.jellyrekt.goldstandard.config.ConfigFile;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.deposit.CommodityDepositor;
import com.jellyrekt.goldstandard.deposit.DepositCommandHandler;
import com.jellyrekt.goldstandard.deposit.DepositCommandRegistrar;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import com.jellyrekt.goldstandard.economy.EconomyPresenceCheck;
import com.jellyrekt.goldstandard.economy.VaultUnlockedRequirement;
import com.jellyrekt.goldstandard.withdraw.CommodityWithdrawer;
import com.jellyrekt.goldstandard.withdraw.WithdrawCommandHandler;
import com.jellyrekt.goldstandard.withdraw.WithdrawCommandRegistrar;
import java.io.File;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.incendo.cloud.CommandManager;

public final class GoldStandard extends JavaPlugin {

    @Override
    public void onEnable() {
        new PluginStartup(this).run(this::buildObjectGraph);
    }

    private void buildObjectGraph() {
        new VaultUnlockedRequirement(this::isClassLoadable).check();
        CommodityRecord record = new CommodityRecord(new File(getDataFolder(), "state.yml"));
        Optional<Material> recorded = record.read();
        GoldStandardConfig config = loadConfig(recorded);
        EconomyLookup economyLookup = new EconomyLookup(getServer().getServicesManager(), getName(), config);
        registerEconomyPresenceCheck(economyLookup);
        registerCommands(economyLookup, config, new CurrentCommodity(config, recorded, record));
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

    private void registerEconomyPresenceCheck(EconomyLookup economyLookup) {
        getServer().getPluginManager().registerEvents(new EconomyPresenceCheck(economyLookup, this), this);
    }

    private void registerCommands(
            EconomyLookup economyLookup, GoldStandardConfig config, CurrentCommodity currentCommodity) {
        CommandManager<CommandSender> commandManager = new CommandManagerFactory(this).create();
        CommodityInventoryOperator operator = new CommodityInventoryOperator(currentCommodity::get);
        CommodityDepositor depositor =
                new CommodityDepositor(economyLookup, config, currentCommodity, operator, getLogger());
        new DepositCommandRegistrar(commandManager, new DepositCommandHandler(depositor)).register();
        CommodityWithdrawer withdrawer =
                new CommodityWithdrawer(economyLookup, config, currentCommodity, operator, getLogger());
        new WithdrawCommandRegistrar(commandManager, new WithdrawCommandHandler(withdrawer)).register();
    }
}
