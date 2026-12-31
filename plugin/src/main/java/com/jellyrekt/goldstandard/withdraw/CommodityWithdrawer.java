package com.jellyrekt.goldstandard.withdraw;

import com.jellyrekt.goldstandard.commands.Amount;
import com.jellyrekt.goldstandard.commodity.CommodityInventoryOperator;
import com.jellyrekt.goldstandard.commodity.CurrentCommodity;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
import net.milkbowl.vault2.economy.EconomyResponse.ResponseType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Turns a player's economy balance back into commodity items. Call it on the server thread, so that
 * nothing changes the inventory between the capacity check, the withdrawal and the give.
 */
public final class CommodityWithdrawer {

    private final EconomyLookup economyLookup;
    private final GoldStandardConfig config;
    private final CurrentCommodity currentCommodity;
    private final CommodityInventoryOperator operator;
    private final Logger logger;

    public CommodityWithdrawer(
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

    public WithdrawResult withdraw(Player player, Amount amount) {
        if (!amount.isAll() && amount.requested() < 1) {
            return WithdrawResult.invalidAmount();
        }
        Optional<Economy> economy = economyLookup.economy();
        if (economy.isEmpty()) {
            logFailure("no economy provider is registered with VaultUnlocked");
            return WithdrawResult.economyUnavailable();
        }
        Optional<String> currency = economyLookup.currency(economy.get());
        if (currency.isEmpty()) {
            logFailure(String.format("the economy provider has no currency named '%s'",
                    economyLookup.configuredCurrency().orElse("")));
            return WithdrawResult.currencyUnavailable();
        }
        Account account = new Account(economy.get(), player, currency.get());
        if (!account.exists()) {
            return WithdrawResult.noAccount();
        }
        int affordable = account.affordable();
        int capacity = operator.capacity(player.getInventory());
        WithdrawResult.Cap binding = bindingCap(affordable, capacity);
        int withdrawing = amount.orAtMost(Math.min(affordable, capacity));
        if (withdrawing < 1) {
            return WithdrawResult.nothingToWithdraw(binding);
        }
        WithdrawResult.Cap cap = amount.isAll() || withdrawing == amount.requested()
                ? WithdrawResult.Cap.NONE
                : binding;
        try {
            currentCommodity.record();
        } catch (IllegalStateException ex) {
            logFailure("the commodity could not be recorded", ex);
            return WithdrawResult.commodityNotRecorded();
        }
        return exchange(account, player.getInventory(), withdrawing, cap);
    }

    /** When both bind equally the balance is the one reported, as the reason a player can act on. */
    private static WithdrawResult.Cap bindingCap(int affordable, int capacity) {
        return affordable <= capacity ? WithdrawResult.Cap.BALANCE : WithdrawResult.Cap.INVENTORY;
    }

    private WithdrawResult exchange(Account account, Inventory inventory, int amount, WithdrawResult.Cap cap) {
        BigDecimal withdrawn = BigDecimal.valueOf(amount);
        EconomyResponse response = account.withdraw(withdrawn);
        if (response.type != ResponseType.SUCCESS) {
            return WithdrawResult.rejected(response.errorMessage);
        }
        try {
            operator.give(inventory, amount);
        } catch (IllegalStateException ex) {
            logFailure(String.format("the items could not be given, so %d was put back", amount), ex);
            account.deposit(withdrawn);
            return WithdrawResult.itemsNotGiven();
        }
        return WithdrawResult.success(account.format(withdrawn), account.format(response.balance), cap);
    }

    private void logFailure(String reason) {
        logger.log(Level.SEVERE, withdrawFailed(reason));
    }

    private void logFailure(String reason, Throwable cause) {
        logger.log(Level.SEVERE, withdrawFailed(reason), cause);
    }

    private String withdrawFailed(String reason) {
        return String.format("%s tried to withdraw but %s", economyLookup.pluginName(), reason);
    }

    private String worldOf(Player player) {
        return config.world().orElseGet(() -> player.getWorld().getName());
    }

    /** One player's balance in one currency and one world, as the provider addresses it. */
    private final class Account {

        private final Economy economy;
        private final UUID player;
        private final String world;
        private final String currency;

        private Account(Economy economy, Player player, String currency) {
            this.economy = economy;
            this.player = player.getUniqueId();
            this.world = worldOf(player);
            this.currency = currency;
        }

        private boolean exists() {
            return economy.hasAccount(player, world);
        }

        /** Only whole units can be withdrawn, so a fractional balance keeps its fraction. */
        private int affordable() {
            return economy.getBalance(economyLookup.pluginName(), player, world, currency)
                    .setScale(0, RoundingMode.FLOOR)
                    .intValue();
        }

        private EconomyResponse withdraw(BigDecimal amount) {
            return economy.withdraw(economyLookup.pluginName(), player, world, currency, amount);
        }

        private void deposit(BigDecimal amount) {
            economy.deposit(economyLookup.pluginName(), player, world, currency, amount);
        }

        private String format(BigDecimal amount) {
            return economy.format(economyLookup.pluginName(), amount, currency);
        }
    }
}
