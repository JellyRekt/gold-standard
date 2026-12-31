package com.jellyrekt.goldstandard.withdraw;

import com.jellyrekt.goldstandard.commands.Amount;
import com.jellyrekt.goldstandard.commodity.CommodityInventoryOperator;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
import org.bukkit.entity.Player;

/**
 * Turns a player's economy balance back into commodity items. Call it on the server thread, so that
 * nothing changes the inventory between the capacity check, the withdrawal and the give.
 */
public final class CommodityWithdrawer {

    private final EconomyLookup economyLookup;
    private final GoldStandardConfig config;
    private final CommodityInventoryOperator operator;

    public CommodityWithdrawer(
            EconomyLookup economyLookup, GoldStandardConfig config, CommodityInventoryOperator operator) {
        this.economyLookup = economyLookup;
        this.config = config;
        this.operator = operator;
    }

    public WithdrawResult withdraw(Player player, Amount amount) {
        if (amount.requested() < 1) {
            return WithdrawResult.invalidAmount();
        }
        Economy economy = economyLookup.economy().orElseThrow();
        String currency = economyLookup.currency(economy).orElseThrow();
        String world = worldOf(player);
        int maximum = Math.min(
                affordable(economy, player, world, currency), operator.capacity(player.getInventory()));
        return exchange(economy, player, world, currency, Math.min(amount.requested(), maximum));
    }

    /** Only whole units can be withdrawn, so a fractional balance keeps its fraction. */
    private int affordable(Economy economy, Player player, String world, String currency) {
        BigDecimal balance = economy.getBalance(economyLookup.pluginName(), player.getUniqueId(), world, currency);
        return balance.setScale(0, RoundingMode.FLOOR).intValue();
    }

    private WithdrawResult exchange(Economy economy, Player player, String world, String currency, int amount) {
        BigDecimal withdrawn = BigDecimal.valueOf(amount);
        EconomyResponse response =
                economy.withdraw(economyLookup.pluginName(), player.getUniqueId(), world, currency, withdrawn);
        operator.give(player.getInventory(), amount);
        return WithdrawResult.success(
                format(economy, withdrawn, currency), format(economy, response.balance, currency));
    }

    private String format(Economy economy, BigDecimal amount, String currency) {
        return economy.format(economyLookup.pluginName(), amount, currency);
    }

    private String worldOf(Player player) {
        return config.world().orElseGet(() -> player.getWorld().getName());
    }
}
