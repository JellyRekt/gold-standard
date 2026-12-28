package com.jellyrekt.goldstandard.deposit;

import com.jellyrekt.goldstandard.commodity.CommodityInventoryOperator;
import com.jellyrekt.goldstandard.commodity.CurrentCommodity;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import java.math.BigDecimal;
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
    private final String pluginName;
    private final CurrentCommodity currentCommodity;
    private final CommodityInventoryOperator operator;

    public CommodityDeposit(
            EconomyLookup economyLookup,
            GoldStandardConfig config,
            String pluginName,
            CurrentCommodity currentCommodity,
            CommodityInventoryOperator operator) {
        this.economyLookup = economyLookup;
        this.config = config;
        this.pluginName = pluginName;
        this.currentCommodity = currentCommodity;
        this.operator = operator;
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
        Economy economy = economyLookup.economy().orElseThrow();
        String currency = economyLookup.currency(economy).orElseThrow();
        String world = worldOf(player);
        try {
            currentCommodity.record();
        } catch (IllegalStateException ex) {
            return DepositResult.commodityNotRecorded();
        }
        operator.remove(inventory, amount);
        return DepositResult.success(
                economy.deposit(pluginName, player.getUniqueId(), world, currency, BigDecimal.valueOf(amount))
                        .balance);
    }

    private String worldOf(Player player) {
        return config.world().orElseGet(() -> player.getWorld().getName());
    }
}
