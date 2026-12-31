package com.jellyrekt.goldstandard.withdraw;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jellyrekt.goldstandard.commands.Amount;
import org.bukkit.entity.Player;
import org.incendo.cloud.context.CommandContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.OngoingStubbing;

class WithdrawCommandHandlerTests {

    private CommodityWithdrawer withdrawer;
    private Player player;
    private CommandContext<Player> context;
    private Amount amount;
    private WithdrawCommandHandler handler;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        withdrawer = mock(CommodityWithdrawer.class);
        player = mock(Player.class);
        context = mock(CommandContext.class);
        amount = Amount.of(4);
        when(context.sender()).thenReturn(player);
        when(context.<Amount>get(WithdrawCommandHandler.AMOUNT_ARGUMENT)).thenReturn(amount);
        handler = new WithdrawCommandHandler(withdrawer);
    }

    @Test
    void withdrawsTheGivenAmountForTheSender() {
        whenWithdrawing().thenReturn(WithdrawResult.success("4 Gold", "10 Gold", WithdrawResult.Cap.NONE));

        handler.execute(context);

        verify(withdrawer).withdraw(player, amount);
        verify(player).sendMessage("Withdrew 4 Gold. Your balance is now 10 Gold.");
    }

    @Test
    void saysWhenTheBalanceHeldTheWithdrawalBack() {
        whenWithdrawing().thenReturn(WithdrawResult.success("4 Gold", "0 Gold", WithdrawResult.Cap.BALANCE));

        handler.execute(context);

        verify(player).sendMessage("Withdrew 4 Gold, all your balance allowed. Your balance is now 0 Gold.");
    }

    @Test
    void saysWhenTheInventoryHeldTheWithdrawalBack() {
        whenWithdrawing().thenReturn(WithdrawResult.success("4 Gold", "6 Gold", WithdrawResult.Cap.INVENTORY));

        handler.execute(context);

        verify(player).sendMessage("Withdrew 4 Gold, all your inventory had room for. Your balance is now 6 Gold.");
    }

    @Test
    void tellsThePlayerTheAmountIsNotUsable() {
        whenWithdrawing().thenReturn(WithdrawResult.invalidAmount());

        handler.execute(context);

        verify(player).sendMessage("You can only withdraw a whole number of items, at least 1, or all.");
    }

    @Test
    void tellsThePlayerTheyHaveNothingToWithdraw() {
        whenWithdrawing().thenReturn(WithdrawResult.nothingToWithdraw(WithdrawResult.Cap.BALANCE));

        handler.execute(context);

        verify(player).sendMessage("You have nothing to withdraw.");
    }

    @Test
    void tellsThePlayerTheyHaveNoRoom() {
        whenWithdrawing().thenReturn(WithdrawResult.nothingToWithdraw(WithdrawResult.Cap.INVENTORY));

        handler.execute(context);

        verify(player).sendMessage("You have no room for anything you could withdraw.");
    }

    @Test
    void treatsAMissingAccountAsAnEmptyBalance() {
        whenWithdrawing().thenReturn(WithdrawResult.noAccount());

        handler.execute(context);

        verify(player).sendMessage("You have nothing to withdraw.");
    }

    @Test
    void tellsThePlayerThereIsNoEconomy() {
        whenWithdrawing().thenReturn(WithdrawResult.economyUnavailable());

        handler.execute(context);

        verify(player).sendMessage("The economy isn't available. Tell an administrator.");
    }

    @Test
    void tellsThePlayerTheEconomyIsMisconfigured() {
        whenWithdrawing().thenReturn(WithdrawResult.currencyUnavailable());

        handler.execute(context);

        verify(player).sendMessage("The economy isn't set up correctly. Tell an administrator.");
    }

    @Test
    void tellsThePlayerNothingWasRecorded() {
        whenWithdrawing().thenReturn(WithdrawResult.commodityNotRecorded());

        handler.execute(context);

        verify(player).sendMessage("GoldStandard couldn't save its state, so nothing was withdrawn. "
                + "Tell an administrator.");
    }

    @Test
    void passesOnTheProvidersReason() {
        whenWithdrawing().thenReturn(WithdrawResult.rejected("Account is frozen"));

        handler.execute(context);

        verify(player).sendMessage("The economy refused the withdrawal: Account is frozen");
    }

    @Test
    void tellsThePlayerTheirBalanceWasPutBack() {
        whenWithdrawing().thenReturn(WithdrawResult.itemsNotGiven());

        handler.execute(context);

        verify(player).sendMessage("The items couldn't be given to you, so your balance was put back. "
                + "Tell an administrator.");
    }

    private OngoingStubbing<WithdrawResult> whenWithdrawing() {
        return when(withdrawer.withdraw(player, amount));
    }
}
