package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

    @Test
    void hasCapacityInPartialMatchingStacksAndEmptySlots() {
        Inventory inventory = inventoryOf(
                gold(10), null, gold(5).named("Event Token"), new TestItemStack(Material.IRON_INGOT, 7), gold(64));

        assertEquals(54 + 64, operator.capacity(inventory));
    }

    @Test
    void hasNoCapacityInAFullInventory() {
        Inventory inventory = inventoryOf(gold(64), new TestItemStack(Material.IRON_INGOT, 1));

        assertEquals(0, operator.capacity(inventory));
    }

    @Test
    void hasCapacityForOneUnstackableItemPerEmptySlot() {
        commodity = new Commodity(new TestItemStack(Material.GOLDEN_SWORD, 1));
        Inventory inventory = inventoryOf(new TestItemStack(Material.GOLDEN_SWORD, 1), null, null);

        assertEquals(2, operator.capacity(inventory));
    }

    @Test
    void doesNotLetAStackOverTheLimitReduceTheCapacity() {
        commodity = new Commodity(gold(1).withMaxStackSize(16));
        Inventory inventory = inventoryOf(gold(64).withMaxStackSize(16), null);

        assertEquals(16, operator.capacity(inventory));
    }

    @Test
    void limitsTheCapacityToTheInventorysOwnStackLimit() {
        Inventory inventory = inventoryOf(gold(10), gold(20), null, null);
        when(inventory.getMaxStackSize()).thenReturn(16);

        assertEquals(6 + 16 + 16, operator.capacity(inventory));
    }

    @Test
    void removesAcrossPartialStacksAndLeavesOtherItems() {
        Inventory inventory = inventoryOf(
                gold(10), null, gold(5).named("Event Token"), gold(20), gold(30));

        operator.remove(inventory, 25);

        assertStorageAmounts(inventory, 0, 0, 5, 5, 30);
    }

    @Test
    void removesOnlyTheAmountFromAStackAboveTheInventorysOwnStackLimit() {
        Inventory inventory = inventoryOf(gold(64), gold(10));
        when(inventory.getMaxStackSize()).thenReturn(16);

        operator.remove(inventory, 4);

        assertStorageAmounts(inventory, 60, 10);
    }

    @Test
    void removesTheExactAmountHeld() {
        Inventory inventory = inventoryOf(gold(10), gold(20));

        operator.remove(inventory, 30);

        assertArrayEquals(new ItemStack[] {null, null}, inventory.getStorageContents());
    }

    @Test
    void removesNothingWhenTooFewAreHeld() {
        Inventory inventory = inventoryOf(gold(10), gold(5).named("Event Token"), gold(20));

        assertThrows(IllegalStateException.class, () -> operator.remove(inventory, 31));

        assertStorageAmounts(inventory, 10, 5, 20);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void refusesToRemoveLessThanOne(int amount) {
        Inventory inventory = inventoryOf(gold(10));

        assertThrows(IllegalArgumentException.class, () -> operator.remove(inventory, amount));

        assertStorageAmounts(inventory, 10);
    }

    @Test
    void givesNewStacksWithinTheItemsLimit() {
        commodity = new Commodity(gold(1).withMaxStackSize(16));
        Inventory inventory = inventoryOf(null, null, null, null);

        operator.give(inventory, 40);

        assertStorageAmounts(inventory, 16, 16, 8, 0);
        assertEquals(40, operator.count(inventory));
    }

    @Test
    void fillsPartialMatchingStacksBeforeEmptySlots() {
        Inventory inventory = inventoryOf(null, gold(10), gold(5).named("Event Token"), gold(60));

        operator.give(inventory, 60);

        assertStorageAmounts(inventory, 2, 64, 5, 64);
    }

    @Test
    void givesAnAmountThatFitsExactly() {
        Inventory inventory = inventoryOf(gold(10), null);

        operator.give(inventory, 54 + 64);

        assertStorageAmounts(inventory, 64, 64);
    }

    @Test
    void givesNothingWhenTheAmountDoesNotFit() {
        Inventory inventory = inventoryOf(gold(10), null);

        assertThrows(IllegalStateException.class, () -> operator.give(inventory, 54 + 64 + 1));

        assertStorageAmounts(inventory, 10, 0);
    }

    @Test
    void givesWithinTheInventorysOwnStackLimit() {
        Inventory inventory = inventoryOf(gold(10), null, null);
        when(inventory.getMaxStackSize()).thenReturn(16);

        operator.give(inventory, 6 + 16 + 4);

        assertStorageAmounts(inventory, 16, 16, 4);
    }

    @Test
    void givesNothingWhenTheAmountExceedsTheInventorysOwnStackLimit() {
        Inventory inventory = inventoryOf(gold(10), null, null);
        when(inventory.getMaxStackSize()).thenReturn(16);

        assertThrows(IllegalStateException.class, () -> operator.give(inventory, 6 + 16 + 16 + 1));

        assertStorageAmounts(inventory, 10, 0, 0);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void refusesToGiveLessThanOne(int amount) {
        Inventory inventory = inventoryOf(gold(10), null);

        assertThrows(IllegalArgumentException.class, () -> operator.give(inventory, amount));

        assertStorageAmounts(inventory, 10, 0);
    }

    private static TestItemStack gold(int amount) {
        return new TestItemStack(Material.GOLD_INGOT, amount);
    }

    private static Inventory inventoryOf(ItemStack... storageSlots) {
        Inventory inventory = mock(Inventory.class);
        when(inventory.getStorageContents()).thenAnswer(invocation -> storageSlots.clone());
        when(inventory.getMaxStackSize()).thenReturn(64);
        when(inventory.getItem(anyInt())).thenAnswer(invocation -> storageSlots[invocation.<Integer>getArgument(0)]);
        doAnswer(invocation -> storageSlots[invocation.<Integer>getArgument(0)] =
                        cutToLimit(invocation.getArgument(1), inventory.getMaxStackSize()))
                .when(inventory).setItem(anyInt(), any());
        return inventory;
    }

    // Spigot's setItem does this without reporting it.
    private static ItemStack cutToLimit(ItemStack stack, int limit) {
        if (stack == null || stack.getAmount() <= limit) {
            return stack;
        }
        ItemStack cut = stack.clone();
        cut.setAmount(limit);
        return cut;
    }

    private static void assertStorageAmounts(Inventory inventory, int... expected) {
        assertArrayEquals(expected, Arrays.stream(inventory.getStorageContents())
                .mapToInt(stack -> stack == null ? 0 : stack.getAmount())
                .toArray());
    }
}
