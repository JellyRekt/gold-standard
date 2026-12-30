package com.jellyrekt.goldstandard.deposit;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.bukkit.entity.Player;
import org.incendo.cloud.context.CommandContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.OngoingStubbing;

class DepositCommandHandlerTests {

    private CommodityDepositor depositor;
    private Player player;
    private CommandContext<Player> context;
    private DepositCommandHandler handler;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        depositor = mock(CommodityDepositor.class);
        player = mock(Player.class);
        context = mock(CommandContext.class);
        when(context.sender()).thenReturn(player);
        when(context.<Integer>get(DepositCommandHandler.AMOUNT_ARGUMENT)).thenReturn(4);
        handler = new DepositCommandHandler(depositor);
    }

    @Test
    void depositsTheGivenAmountForTheSender() {
        whenDepositing().thenReturn(DepositResult.success("4 Gold", "14 Gold"));

        handler.execute(context);

        verify(depositor).deposit(player, 4);
        verify(player).sendMessage("Deposited 4 Gold. Your balance is now 14 Gold.");
    }

    @Test
    void tellsThePlayerTheAmountIsNotUsable() {
        whenDepositing().thenReturn(DepositResult.invalidAmount());

        handler.execute(context);

        verify(player).sendMessage("You can only deposit a whole number of items, at least 1.");
    }

    @Test
    void tellsThePlayerHowMuchTheyActuallyHold() {
        whenDepositing().thenReturn(DepositResult.notEnoughItems(2));

        handler.execute(context);

        verify(player).sendMessage("You don't have 4 to deposit. You have 2.");
    }

    @Test
    void tellsThePlayerThereIsNoEconomy() {
        whenDepositing().thenReturn(DepositResult.economyUnavailable());

        handler.execute(context);

        verify(player).sendMessage("The economy isn't available. Tell an administrator.");
    }

    @Test
    void tellsThePlayerTheEconomyIsMisconfigured() {
        whenDepositing().thenReturn(DepositResult.currencyUnavailable());

        handler.execute(context);

        verify(player).sendMessage("The economy isn't set up correctly. Tell an administrator.");
    }

    @Test
    void tellsThePlayerTheirAccountIsMissing() {
        whenDepositing().thenReturn(DepositResult.accountUnavailable());

        handler.execute(context);

        verify(player).sendMessage("Your account couldn't be opened. Tell an administrator.");
    }

    @Test
    void tellsThePlayerNothingWasRecorded() {
        whenDepositing().thenReturn(DepositResult.commodityNotRecorded());

        handler.execute(context);

        verify(player).sendMessage("GoldStandard couldn't save its state, so nothing was deposited. "
                + "Tell an administrator.");
    }

    @Test
    void passesOnTheProvidersReason() {
        whenDepositing().thenReturn(DepositResult.rejected("Account is frozen"));

        handler.execute(context);

        verify(player).sendMessage("The economy refused the deposit: Account is frozen");
    }

    private OngoingStubbing<DepositResult> whenDepositing() {
        return when(depositor.deposit(player, 4));
    }
}
