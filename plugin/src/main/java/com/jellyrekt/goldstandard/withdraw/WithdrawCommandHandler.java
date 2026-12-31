package com.jellyrekt.goldstandard.withdraw;

import com.jellyrekt.goldstandard.commands.Amount;
import org.bukkit.entity.Player;
import org.incendo.cloud.context.CommandContext;
import org.incendo.cloud.execution.CommandExecutionHandler;

public final class WithdrawCommandHandler implements CommandExecutionHandler<Player> {

    /** The name the registrar gives the amount argument, and the name this handler reads it by. */
    public static final String AMOUNT_ARGUMENT = "amount";

    private final CommodityWithdrawer withdrawer;

    public WithdrawCommandHandler(CommodityWithdrawer withdrawer) {
        this.withdrawer = withdrawer;
    }

    @Override
    public void execute(CommandContext<Player> context) {
        Player player = context.sender();
        player.sendMessage(messageFor(withdrawer.withdraw(player, context.get(AMOUNT_ARGUMENT))));
    }

    private static String messageFor(WithdrawResult result) {
        return switch (result.outcome()) {
            case SUCCESS -> successMessage(result);
            case INVALID_AMOUNT -> "You can only withdraw a whole number of items, at least 1, or all.";
            case NOTHING_TO_WITHDRAW -> result.cap() == WithdrawResult.Cap.INVENTORY
                    ? "You have no room for anything you could withdraw."
                    : "You have nothing to withdraw.";
            case NO_ACCOUNT -> "You have nothing to withdraw.";
            case ECONOMY_UNAVAILABLE -> "The economy isn't available. Tell an administrator.";
            case CURRENCY_UNAVAILABLE -> "The economy isn't set up correctly. Tell an administrator.";
            case COMMODITY_NOT_RECORDED ->
                    "GoldStandard couldn't save its state, so nothing was withdrawn. Tell an administrator.";
            case REJECTED -> String.format("The economy refused the withdrawal: %s", result.reason());
            case ITEMS_NOT_GIVEN ->
                    "The items couldn't be given to you, so your balance was put back. Tell an administrator.";
        };
    }

    private static String successMessage(WithdrawResult result) {
        return String.format("Withdrew %s%s. Your balance is now %s.",
                result.formattedAmount(), capReason(result.cap()), result.formattedBalance());
    }

    private static String capReason(WithdrawResult.Cap cap) {
        return switch (cap) {
            case NONE -> "";
            case BALANCE -> ", all your balance allowed";
            case INVENTORY -> ", all your inventory had room for";
        };
    }
}
