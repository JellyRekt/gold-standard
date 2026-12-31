package com.jellyrekt.goldstandard.withdraw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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
import com.jellyrekt.storage.configuration.file.yaml.StringYamlConfigurationProvider;
import java.util.UUID;
import net.milkbowl.vault2.economy.Economy;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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
    private CommodityWithdrawer withdrawer;

    @BeforeEach
    void setUp() {
        provider = new StringYamlConfigurationProvider("commodity:\n  material: GOLD_INGOT\n");
        config = new GoldStandardConfig(provider);
        services = mock(ServicesManager.class);
        economy = mock(Economy.class);
        when(services.load(Economy.class)).thenReturn(economy);
        when(economy.getDefaultCurrency(PLUGIN_NAME)).thenReturn(CURRENCY);
        currentCommodity = mock(CurrentCommodity.class);
        when(currentCommodity.get()).thenReturn(new Commodity(gold(1)));
        operator = new CommodityInventoryOperator(currentCommodity::get);
        withdrawer = new CommodityWithdrawer();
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

    private void verifyNothingWasWithdrawn() {
        verify(economy, never()).withdraw(anyString(), any(), anyString(), anyString(), any());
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
