package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

class CommodityInventoryOperatorTests {

    private Commodity commodity = new Commodity(gold(1));
    private final CommodityInventoryOperator operator = new CommodityInventoryOperator(() -> commodity);

    @Test
    void countsOnlyMatchingStacks() {
        Inventory inventory = inventoryOf(
                gold(10), null, gold(5).named("Event Token"), new TestItemStack(Material.IRON_INGOT, 7), gold(3));

        assertEquals(13, operator.count(inventory));
    }

    @Test
    void usesTheCommodityAtTheTimeOfEachCall() {
        Inventory inventory = inventoryOf(gold(10), new TestItemStack(Material.IRON_INGOT, 7));
        assertEquals(10, operator.count(inventory));

        commodity = new Commodity(new TestItemStack(Material.IRON_INGOT, 1));

        assertEquals(7, operator.count(inventory));
    }

    private static TestItemStack gold(int amount) {
        return new TestItemStack(Material.GOLD_INGOT, amount);
    }

    private static Inventory inventoryOf(ItemStack... storageSlots) {
        Inventory inventory = mock(Inventory.class);
        when(inventory.getStorageContents()).thenAnswer(invocation -> storageSlots.clone());
        return inventory;
    }
}
