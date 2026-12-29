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
import net.milkbowl.vault2.economy.EconomyResponse;
import net.milkbowl.vault2.economy.EconomyResponse.ResponseType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Turns a player's commodity items into economy balance. Call it on the server thread, so that nothing
 * changes the inventory between the count, the removal and the deposit.
 */
public final class CommodityDepositor {

    private final EconomyLookup economyLookup;
    private final GoldStandardConfig config;
    private final CurrentCommodity currentCommodity;
    private final CommodityInventoryOperator operator;
    private final Logger logger;

    public CommodityDepositor(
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
        int held = operator.count(player.getInventory());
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
        String world = worldOf(player);
        if (!hasOrCreatesAccount(economy.get(), player, world)) {
            return DepositResult.accountUnavailable();
        }
        try {
            currentCommodity.record();
        } catch (IllegalStateException ex) {
            logFailure("the commodity could not be recorded", ex);
            return DepositResult.commodityNotRecorded();
        }
        return exchange(economy.get(), player, world, currency.get(), amount);
    }

    /** The items leave the inventory and come straight back if the provider won't take the deposit. */
    private DepositResult exchange(Economy economy, Player player, String world, String currency, int amount) {
        Inventory inventory = player.getInventory();
        operator.remove(inventory, amount);
        BigDecimal deposited = BigDecimal.valueOf(amount);
        EconomyResponse response =
                economy.deposit(economyLookup.pluginName(), player.getUniqueId(), world, currency, deposited);
        if (response.type != ResponseType.SUCCESS) {
            operator.give(inventory, amount);
            return DepositResult.rejected(response.errorMessage);
        }
        return DepositResult.success(
                format(economy, deposited, currency), format(economy, response.balance, currency));
    }

    private String format(Economy economy, BigDecimal amount, String currency) {
        return economy.format(economyLookup.pluginName(), amount, currency);
    }

    private boolean hasOrCreatesAccount(Economy economy, Player player, String world) {
        return economy.hasAccount(player.getUniqueId(), world)
                || economy.createAccount(player.getUniqueId(), player.getName(), world, true);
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
