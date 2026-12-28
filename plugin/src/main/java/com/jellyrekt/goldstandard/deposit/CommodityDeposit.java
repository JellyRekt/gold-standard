package com.jellyrekt.goldstandard.deposit;

import com.jellyrekt.goldstandard.commodity.CommodityInventoryOperator;
import com.jellyrekt.goldstandard.commodity.CurrentCommodity;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.milkbowl.vault2.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Turns a player's commodity items into economy balance. Call it on the server thread, so that nothing
 * changes the inventory between the count, the removal and the deposit.
 */
public final class CommodityDeposit {

    private final EconomyLookup economyLookup;
    private final GoldStandardConfig config;
    private final CurrentCommodity currentCommodity;
    private final CommodityInventoryOperator operator;
    private final Logger logger;

    public CommodityDeposit(
            EconomyLookup economyLookup,
            GoldStandardConfig config,
            CurrentCommodity currentCommodity,
            CommodityInventoryOperator operator,
            Logger logger) {
        this.economyLookup = economyLookup;
        this.config = config;
        this.currentCommodity = currentCommodity;
        this.operator = operator;
        this.logger = logger;
    }

    public DepositResult deposit(Player player, int amount) {
        if (amount < 1) {
            return DepositResult.invalidAmount();
        }
        Inventory inventory = player.getInventory();
        int held = operator.count(inventory);
        if (held < amount) {
            return DepositResult.notEnoughItems(held);
        }
        Optional<Economy> economy = economyLookup.economy();
        if (economy.isEmpty()) {
            logFailure("no economy provider is registered with VaultUnlocked");
            return DepositResult.economyUnavailable();
        }
        Optional<String> currency = economyLookup.currency(economy.get());
        if (currency.isEmpty()) {
            logFailure(String.format("the economy provider has no currency named '%s'",
                    economyLookup.configuredCurrency().orElse("")));
            return DepositResult.currencyUnavailable();
        }
        try {
            currentCommodity.record();
        } catch (IllegalStateException ex) {
            logFailure("the commodity could not be recorded", ex);
            return DepositResult.commodityNotRecorded();
        }
        operator.remove(inventory, amount);
        return DepositResult.success(economy.get()
                .deposit(economyLookup.pluginName(), player.getUniqueId(), worldOf(player), currency.get(),
                        BigDecimal.valueOf(amount))
                .balance);
    }

    private void logFailure(String reason) {
        logger.log(Level.SEVERE, depositFailed(reason));
    }

    private void logFailure(String reason, Throwable cause) {
        logger.log(Level.SEVERE, depositFailed(reason), cause);
    }

    private String depositFailed(String reason) {
        return String.format("%s tried to deposit but %s", economyLookup.pluginName(), reason);
    }

    private String worldOf(Player player) {
        return config.world().orElseGet(() -> player.getWorld().getName());
    }
}
