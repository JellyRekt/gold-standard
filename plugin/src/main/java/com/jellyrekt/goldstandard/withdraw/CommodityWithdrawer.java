package com.jellyrekt.goldstandard.withdraw;

import com.jellyrekt.goldstandard.commands.Amount;
import org.bukkit.entity.Player;

/**
 * Turns a player's economy balance back into commodity items. Call it on the server thread, so that
 * nothing changes the inventory between the capacity check, the withdrawal and the give.
 */
public final class CommodityWithdrawer {

    public WithdrawResult withdraw(Player player, Amount amount) {
        return WithdrawResult.invalidAmount();
    }
}
