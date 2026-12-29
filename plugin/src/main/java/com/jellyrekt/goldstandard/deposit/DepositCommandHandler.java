package com.jellyrekt.goldstandard.deposit;

import org.bukkit.entity.Player;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.execution.CommandExecutionHandler;

public final class DepositCommandHandler implements CommandExecutionHandler<Player> {

    private final CommodityDepositor depositor;

    public DepositCommandHandler(CommodityDepositor depositor) {
        this.depositor = depositor;
    }

    @Override
    public void execute(CommandContext<Player> context) {
        Player player = context.sender();
        int amount = context.get("amount");
        player.sendMessage(messageFor(depositor.deposit(player, amount), amount));
    }

    private static String messageFor(DepositResult result, int amount) {
        return switch (result.outcome()) {
            case SUCCESS -> String.format("Deposited %s. Your balance is now %s.",
                    result.formattedAmount(), result.formattedBalance());
            case INVALID_AMOUNT -> "You can only deposit a whole number of items, at least 1.";
            case NOT_ENOUGH_ITEMS ->
                    String.format("You don't have %d to deposit. You have %d.", amount, result.held());
            case ECONOMY_UNAVAILABLE -> "The economy isn't available. Tell an administrator.";
            case CURRENCY_UNAVAILABLE -> "The economy isn't set up correctly. Tell an administrator.";
            case ACCOUNT_UNAVAILABLE -> "Your account couldn't be opened. Tell an administrator.";
            case COMMODITY_NOT_RECORDED ->
                    "GoldStandard couldn't save its state, so nothing was deposited. Tell an administrator.";
            case REJECTED -> String.format("The economy refused the deposit: %s", result.reason());
        };
    }
}
