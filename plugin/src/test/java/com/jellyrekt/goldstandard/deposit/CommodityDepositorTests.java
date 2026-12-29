package com.jellyrekt.goldstandard.deposit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.stubbing.OngoingStubbing;

class CommodityDepositorTests {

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
    private CommodityDepositor depositor;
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
        depositor = new CommodityDepositor(
                new EconomyLookup(services, PLUGIN_NAME, config),
                config,
                currentCommodity,
                operator,
                capturingLogger());
    }

    @Test
    void takesTheItemsAndAddsTheAmountToTheBalance() {
        Player player = playerHolding(gold(10));
        whenDepositing(4).thenReturn(accepted(14));

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.SUCCESS, result.outcome());
        assertEquals(6, operator.count(player.getInventory()));
    }

    @Test
    void letsTheProviderFormatTheAmountAndTheNewBalance() {
        Player player = playerHolding(gold(10));
        whenDepositing(4).thenReturn(accepted(14));
        when(economy.format(PLUGIN_NAME, BigDecimal.valueOf(4), CURRENCY)).thenReturn("4 Gold");
        when(economy.format(PLUGIN_NAME, BigDecimal.valueOf(14), CURRENCY)).thenReturn("14 Gold");

        DepositResult result = depositor.deposit(player, 4);

        assertEquals("4 Gold", result.formattedAmount());
        assertEquals("14 Gold", result.formattedBalance());
    }

    @Test
    void recordsTheCommodityBeforeTakingTheItems() {
        Player player = playerHolding(gold(10));
        whenDepositing(4).thenReturn(accepted(14));

        depositor.deposit(player, 4);

        verify(currentCommodity).record();
    }

    @Test
    void leavesTheItemsWhenTheCommodityCannotBeRecorded() {
        Player player = playerHolding(gold(10));
        doThrow(new IllegalStateException("no disk")).when(currentCommodity).record();

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.COMMODITY_NOT_RECORDED, result.outcome());
        assertEquals(10, operator.count(player.getInventory()));
        assertLogged(Level.SEVERE);
        assertEquals("no disk", logged.get(0).getThrown().getMessage());
        verifyNothingWasDeposited();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -64})
    void rejectsAnAmountThatIsNotPositive(int amount) {
        Player player = playerHolding(gold(10));

        DepositResult result = depositor.deposit(player, amount);

        assertEquals(DepositResult.Outcome.INVALID_AMOUNT, result.outcome());
        assertEquals(10, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        verifyNothingWasDeposited();
    }

    @Test
    void rejectsAnAmountTheHeldItemsCannotCover() {
        Player player = playerHolding(gold(3), gold(2));

        DepositResult result = depositor.deposit(player, 6);

        assertEquals(DepositResult.Outcome.NOT_ENOUGH_ITEMS, result.outcome());
        assertEquals(5, result.held());
        assertEquals(5, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        verifyNothingWasDeposited();
    }

    @Test
    void rejectsADepositWithNoEconomyProvider() {
        when(services.load(Economy.class)).thenReturn(null);
        Player player = playerHolding(gold(10));

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.ECONOMY_UNAVAILABLE, result.outcome());
        assertEquals(10, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        assertLogged(Level.SEVERE);
    }

    @Test
    void rejectsADepositWhenTheProviderLacksTheConfiguredCurrency() {
        provider.getFileConfiguration().set("currency", "Doubloon");
        Player player = playerHolding(gold(10));

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.CURRENCY_UNAVAILABLE, result.outcome());
        assertEquals(10, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        verifyNothingWasDeposited();
        assertLogged(Level.SEVERE);
    }

    @Test
    void createsTheAccountBeforeDepositingWhenThePlayerHasNone() {
        when(economy.hasAccount(PLAYER_ID, PLAYER_WORLD)).thenReturn(false);
        when(economy.createAccount(PLAYER_ID, "Steve", PLAYER_WORLD, true)).thenReturn(true);
        Player player = playerHolding(gold(10));
        whenDepositing(4).thenReturn(accepted(4));

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.SUCCESS, result.outcome());
        assertEquals(6, operator.count(player.getInventory()));
    }

    @Test
    void leavesTheItemsWhenTheAccountCannotBeCreated() {
        when(economy.hasAccount(PLAYER_ID, PLAYER_WORLD)).thenReturn(false);
        when(economy.createAccount(PLAYER_ID, "Steve", PLAYER_WORLD, true)).thenReturn(false);
        Player player = playerHolding(gold(10));

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.ACCOUNT_UNAVAILABLE, result.outcome());
        assertEquals(10, operator.count(player.getInventory()));
        verify(currentCommodity, never()).record();
        verifyNothingWasDeposited();
    }

    @Test
    void givesTheItemsBackWhenTheProviderRejectsTheDeposit() {
        Player player = playerHolding(gold(10));
        whenDepositing(4).thenReturn(new EconomyResponse(
                BigDecimal.valueOf(4), BigDecimal.TEN, ResponseType.FAILURE, "Account is frozen"));

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.REJECTED, result.outcome());
        assertEquals("Account is frozen", result.reason());
        assertEquals(10, operator.count(player.getInventory()));
    }

    @Test
    void addressesTheConfiguredWorldRatherThanThePlayersWhenOneIsSet() {
        provider.getFileConfiguration().set("world", "economy_world");
        when(economy.hasAccount(PLAYER_ID, "economy_world")).thenReturn(true);
        Player player = playerHolding(gold(10));
        when(economy.deposit(PLUGIN_NAME, PLAYER_ID, "economy_world", CURRENCY, BigDecimal.valueOf(4)))
                .thenReturn(accepted(14));

        DepositResult result = depositor.deposit(player, 4);

        assertEquals(DepositResult.Outcome.SUCCESS, result.outcome());
        assertEquals(6, operator.count(player.getInventory()));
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

    private void verifyNothingWasDeposited() {
        verify(economy, never()).deposit(anyString(), any(), anyString(), anyString(), any());
    }

    private OngoingStubbing<EconomyResponse> whenDepositing(int amount) {
        return when(economy.deposit(PLUGIN_NAME, PLAYER_ID, PLAYER_WORLD, CURRENCY, BigDecimal.valueOf(amount)));
    }

    private static EconomyResponse accepted(int balance) {
        return new EconomyResponse(BigDecimal.ONE, BigDecimal.valueOf(balance), ResponseType.SUCCESS, "");
    }

    private static Player playerHolding(TestItemStack... storageSlots) {
        Player player = mock(Player.class);
        PlayerInventory inventory = TestInventory.playerInventoryOf(storageSlots);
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
