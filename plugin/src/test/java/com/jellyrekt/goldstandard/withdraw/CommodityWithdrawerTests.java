package com.jellyrekt.goldstandard.withdraw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.jellyrekt.goldstandard.commands.Amount;
import com.jellyrekt.goldstandard.commodity.Commodity;
import com.jellyrekt.goldstandard.commodity.CommodityInventoryOperator;
import com.jellyrekt.goldstandard.commodity.CurrentCommodity;
import com.jellyrekt.goldstandard.commodity.TestInventory;
import com.jellyrekt.goldstandard.commodity.TestItemStack;
import com.jellyrekt.goldstandard.config.GoldStandardConfig;
import com.jellyrekt.goldstandard.economy.EconomyLookup;
import com.jellyrekt.storage.configuration.file.yaml.StringYamlConfigurationProvider;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
import net.milkbowl.vault2.economy.EconomyResponse.ResponseType;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.stubbing.OngoingStubbing;

class CommodityWithdrawerTests {

    private static final String PLUGIN_NAME = "GoldStandard";
    private static final String CURRENCY = "Gold";
    private static final String PLAYER_WORLD = "world";
    private static final UUID PLAYER_ID = UUID.randomUUID();

    private StringYamlConfigurationProvider provider;
    private GoldStandardConfig config;
    private ServicesManager services;
    private Economy economy;
    private CurrentCommodity currentCommodity;
    private CommodityInventoryOperator operator;
    private EconomyLookup economyLookup;
    private CommodityWithdrawer withdrawer;
    private final List<LogRecord> logged = new ArrayList<>();

    @BeforeEach
    void setUp() {
        provider = new StringYamlConfigurationProvider("commodity:\n  material: GOLD_INGOT\n");
        config = new GoldStandardConfig(provider);
        services = mock(ServicesManager.class);
        economy = mock(Economy.class);
        when(services.load(Economy.class)).thenReturn(economy);
        when(economy.getDefaultCurrency(PLUGIN_NAME)).thenReturn(CURRENCY);
        when(economy.hasAccount(any(UUID.class), anyString())).thenReturn(true);
        currentCommodity = mock(CurrentCommodity.class);
        when(currentCommodity.get()).thenReturn(new Commodity(gold(1)));
        operator = new CommodityInventoryOperator(currentCommodity::get);
        whenBalanceIs("100");
        economyLookup = new EconomyLookup(services, PLUGIN_NAME, config);
        withdrawer = new CommodityWithdrawer(
                economyLookup,
                config,
                currentCommodity,
                operator,
                capturingLogger());
    }

    @Test
    void takesTheAmountFromTheBalanceAndGivesTheItems() {
        Player player = playerHolding(gold(2));
        whenWithdrawing(4).thenReturn(accepted(16));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals(WithdrawResult.Outcome.SUCCESS, result.outcome());
        assertEquals(WithdrawResult.Cap.NONE, result.cap());
        assertEquals(6, operator.count(player.getInventory()));
    }

    @Test
    void letsTheProviderFormatTheAmountAndTheNewBalance() {
        Player player = playerHolding(gold(2));
        whenWithdrawing(4).thenReturn(accepted(16));
        when(economy.format(PLUGIN_NAME, BigDecimal.valueOf(4), CURRENCY)).thenReturn("4 Gold");
        when(economy.format(PLUGIN_NAME, BigDecimal.valueOf(16), CURRENCY)).thenReturn("16 Gold");

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals("4 Gold", result.formattedAmount());
        assertEquals("16 Gold", result.formattedBalance());
    }

    @Test
    void withdrawsOnlyTheWholePartOfTheBalance() {
        whenBalanceIs("14.6");
        Player player = playerWithRoomForAStack();
        whenWithdrawing(14).thenReturn(accepted("0.6"));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(15));

        assertEquals(WithdrawResult.Outcome.SUCCESS, result.outcome());
        assertEquals(WithdrawResult.Cap.BALANCE, result.cap());
        assertEquals(14, operator.count(player.getInventory()));
    }

    @Test
    void withdrawsOnlyWhatTheInventoryHasRoomFor() {
        Player player = playerHolding(gold(60));
        whenWithdrawing(4).thenReturn(accepted(96));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(10));

        assertEquals(WithdrawResult.Outcome.SUCCESS, result.outcome());
        assertEquals(WithdrawResult.Cap.INVENTORY, result.cap());
        assertEquals(64, operator.count(player.getInventory()));
    }

    @Test
    void capsAWithdrawalAtTheBalanceWhenItIsTheSmallerOfTheTwo() {
        whenBalanceIs("3.2");
        Player player = playerHolding(gold(60));
        whenWithdrawing(3).thenReturn(accepted("0.2"));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(10));

        assertEquals(WithdrawResult.Cap.BALANCE, result.cap());
        assertEquals(63, operator.count(player.getInventory()));
    }

    @Test
    void capsAWithdrawalAtTheInventoryWhenItIsTheSmallerOfTheTwo() {
        whenBalanceIs("5.9");
        Player player = playerHolding(gold(60));
        whenWithdrawing(4).thenReturn(accepted("1.9"));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(10));

        assertEquals(WithdrawResult.Cap.INVENTORY, result.cap());
        assertEquals(64, operator.count(player.getInventory()));
    }

    @Test
    void withdrawsNothingWhenTheBalanceHasNoWholeUnit() {
        whenBalanceIs("0.4");
        Player player = playerWithRoomForAStack();

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(10));

        assertEquals(WithdrawResult.Outcome.NOTHING_TO_WITHDRAW, result.outcome());
        assertEquals(WithdrawResult.Cap.BALANCE, result.cap());
        assertEquals(0, operator.count(player.getInventory()));
        verifyNothingWasWithdrawn();
    }

    @Test
    void withdrawsNothingWhenTheInventoryIsFull() {
        Player player = playerHolding(gold(64));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(10));

        assertEquals(WithdrawResult.Outcome.NOTHING_TO_WITHDRAW, result.outcome());
        assertEquals(WithdrawResult.Cap.INVENTORY, result.cap());
        assertEquals(64, operator.count(player.getInventory()));
        verifyNothingWasWithdrawn();
    }

    @Test
    void doesNotOpenAnAccountForAPlayerWhoHasNone() {
        when(economy.hasAccount(PLAYER_ID, PLAYER_WORLD)).thenReturn(false);
        Player player = playerWithRoomForAStack();

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(10));

        assertEquals(WithdrawResult.Outcome.NO_ACCOUNT, result.outcome());
        assertEquals(0, operator.count(player.getInventory()));
        verify(economy, never()).createAccount(any(UUID.class), anyString(), anyString(), anyBoolean());
        verifyNothingWasWithdrawn();
    }

    @Test
    void recordsTheCommodityBeforeWithdrawing() {
        Player player = playerWithRoomForAStack();
        whenWithdrawing(4).thenReturn(accepted(96));

        withdrawer.withdraw(player, Amount.of(4));

        verify(currentCommodity).record();
    }

    @Test
    void leavesTheBalanceWhenTheCommodityCannotBeRecorded() {
        doThrow(new IllegalStateException("no disk")).when(currentCommodity).record();
        Player player = playerWithRoomForAStack();

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals(WithdrawResult.Outcome.COMMODITY_NOT_RECORDED, result.outcome());
        assertEquals(0, operator.count(player.getInventory()));
        assertLogged(Level.SEVERE);
        assertEquals("no disk", logged.get(0).getThrown().getMessage());
        verifyNothingWasWithdrawn();
    }

    @Test
    void rejectsAWithdrawalWithNoEconomyProvider() {
        when(services.load(Economy.class)).thenReturn(null);
        Player player = playerWithRoomForAStack();

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals(WithdrawResult.Outcome.ECONOMY_UNAVAILABLE, result.outcome());
        assertEquals(0, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        assertLogged(Level.SEVERE);
    }

    @Test
    void rejectsAWithdrawalWhenTheProviderLacksTheConfiguredCurrency() {
        provider.getFileConfiguration().set("currency", "Doubloon");
        Player player = playerWithRoomForAStack();

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals(WithdrawResult.Outcome.CURRENCY_UNAVAILABLE, result.outcome());
        assertEquals(0, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        verifyNothingWasWithdrawn();
        assertLogged(Level.SEVERE);
    }

    @Test
    void givesNoItemsWhenTheProviderRefusesTheWithdrawal() {
        Player player = playerWithRoomForAStack();
        whenWithdrawing(4).thenReturn(new EconomyResponse(
                BigDecimal.valueOf(4), BigDecimal.TEN, ResponseType.FAILURE, "Account is frozen"));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals(WithdrawResult.Outcome.REJECTED, result.outcome());
        assertEquals("Account is frozen", result.reason());
        assertEquals(0, operator.count(player.getInventory()));
    }

    @Test
    void putsTheAmountBackWhenTheItemsCannotBeGiven() {
        CommodityInventoryOperator failing = mock(CommodityInventoryOperator.class);
        when(failing.capacity(any(Inventory.class))).thenReturn(64);
        doThrow(new IllegalStateException("no room")).when(failing).give(any(Inventory.class), anyInt());
        CommodityWithdrawer withdrawer =
                new CommodityWithdrawer(economyLookup, config, currentCommodity, failing, capturingLogger());
        Player player = playerWithRoomForAStack();
        whenWithdrawing(4).thenReturn(accepted(96));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals(WithdrawResult.Outcome.ITEMS_NOT_GIVEN, result.outcome());
        verify(economy).deposit(PLUGIN_NAME, PLAYER_ID, PLAYER_WORLD, CURRENCY, BigDecimal.valueOf(4));
        assertLogged(Level.SEVERE);
        assertEquals("no room", logged.get(0).getThrown().getMessage());
    }

    @Test
    void addressesTheConfiguredWorldRatherThanThePlayersWhenOneIsSet() {
        provider.getFileConfiguration().set("world", "economy_world");
        when(economy.getBalance(PLUGIN_NAME, PLAYER_ID, "economy_world", CURRENCY)).thenReturn(new BigDecimal("100"));
        Player player = playerWithRoomForAStack();
        when(economy.withdraw(PLUGIN_NAME, PLAYER_ID, "economy_world", CURRENCY, BigDecimal.valueOf(4)))
                .thenReturn(accepted(96));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(4));

        assertEquals(WithdrawResult.Outcome.SUCCESS, result.outcome());
        assertEquals(4, operator.count(player.getInventory()));
    }

    /**
     * Whatever the outcome, the items the player gains are exactly what left the balance: no case
     * creates or destroys value.
     */
    @ParameterizedTest
    @CsvSource({"100, 2, 4", "14.6, 0, 15", "100, 60, 10", "0.4, 0, 10", "5.9, 60, 10", "3.2, 60, 10", "100, 64, 5"})
    void conservesValueWhateverTheOutcome(String startingBalance, int held, int requested) {
        BigDecimal[] balance = {new BigDecimal(startingBalance)};
        when(economy.getBalance(PLUGIN_NAME, PLAYER_ID, PLAYER_WORLD, CURRENCY)).thenAnswer(call -> balance[0]);
        when(economy.withdraw(eq(PLUGIN_NAME), eq(PLAYER_ID), eq(PLAYER_WORLD), eq(CURRENCY), any(BigDecimal.class)))
                .thenAnswer(call -> {
                    balance[0] = balance[0].subtract(call.getArgument(4));
                    return accepted(balance[0].toPlainString());
                });
        Player player = playerWith(TestInventory.playerInventoryOf(
                held == 0 ? new TestItemStack[1] : new TestItemStack[] {gold(held)}));

        withdrawer.withdraw(player, Amount.of(requested));

        int gained = operator.count(player.getInventory()) - held;
        assertEquals(new BigDecimal(startingBalance).subtract(balance[0]).intValueExact(), gained);
    }

    @Test
    void allWithdrawsTheWholePartOfTheBalance() {
        whenBalanceIs("14.6");
        Player player = playerWithRoomForAStack();
        whenWithdrawing(14).thenReturn(accepted("0.6"));

        WithdrawResult result = withdrawer.withdraw(player, Amount.all());

        assertEquals(WithdrawResult.Outcome.SUCCESS, result.outcome());
        assertEquals(WithdrawResult.Cap.NONE, result.cap());
        assertEquals(14, operator.count(player.getInventory()));
    }

    @Test
    void allWithdrawsOnlyWhatTheInventoryHasRoomFor() {
        Player player = playerHolding(gold(60));
        whenWithdrawing(4).thenReturn(accepted(96));

        WithdrawResult result = withdrawer.withdraw(player, Amount.all());

        assertEquals(WithdrawResult.Outcome.SUCCESS, result.outcome());
        assertEquals(WithdrawResult.Cap.NONE, result.cap());
        assertEquals(64, operator.count(player.getInventory()));
    }

    @Test
    void allWithdrawsNothingWhenThereIsNothingToWithdraw() {
        whenBalanceIs("0.4");
        Player player = playerWithRoomForAStack();

        WithdrawResult result = withdrawer.withdraw(player, Amount.all());

        assertEquals(WithdrawResult.Outcome.NOTHING_TO_WITHDRAW, result.outcome());
        assertEquals(WithdrawResult.Cap.BALANCE, result.cap());
        verifyNothingWasWithdrawn();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -64})
    void rejectsAnAmountThatIsNotPositive(int amount) {
        Player player = playerHolding(gold(10));

        WithdrawResult result = withdrawer.withdraw(player, Amount.of(amount));

        assertEquals(WithdrawResult.Outcome.INVALID_AMOUNT, result.outcome());
        assertEquals(10, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        verifyNothingWasWithdrawn();
    }

    private OngoingStubbing<EconomyResponse> whenWithdrawing(int amount) {
        return when(economy.withdraw(PLUGIN_NAME, PLAYER_ID, PLAYER_WORLD, CURRENCY, BigDecimal.valueOf(amount)));
    }

    private static EconomyResponse accepted(int balance) {
        return accepted(String.valueOf(balance));
    }

    private static EconomyResponse accepted(String balance) {
        return new EconomyResponse(BigDecimal.ONE, new BigDecimal(balance), ResponseType.SUCCESS, "");
    }

    private void whenBalanceIs(String balance) {
        when(economy.getBalance(PLUGIN_NAME, PLAYER_ID, PLAYER_WORLD, CURRENCY)).thenReturn(new BigDecimal(balance));
    }

    private void assertLogged(Level level) {
        assertEquals(1, logged.size());
        assertEquals(level, logged.get(0).getLevel());
    }

    private Logger capturingLogger() {
        Logger logger = Logger.getLogger(getClass().getName() + "." + UUID.randomUUID());
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                logged.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        return logger;
    }

    private void verifyNothingWasWithdrawn() {
        verify(economy, never()).withdraw(anyString(), any(), anyString(), anyString(), any());
    }

    private static Player playerWithRoomForAStack() {
        return playerWith(TestInventory.playerInventoryOf(new TestItemStack[1]));
    }

    private static Player playerHolding(TestItemStack... storageSlots) {
        return playerWith(TestInventory.playerInventoryOf(storageSlots));
    }

    private static Player playerWith(PlayerInventory inventory) {
        Player player = mock(Player.class);
        when(player.getInventory()).thenReturn(inventory);
        when(player.getUniqueId()).thenReturn(PLAYER_ID);
        when(player.getName()).thenReturn("Steve");
        World world = mock(World.class);
        when(world.getName()).thenReturn(PLAYER_WORLD);
        when(player.getWorld()).thenReturn(world);
        return player;
    }

    private static TestItemStack gold(int amount) {
        return new TestItemStack(Material.GOLD_INGOT, amount);
    }
}
