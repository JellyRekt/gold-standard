package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.HashMap;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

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
    void givesAcrossSeveralStacksWithinTheItemsLimit() {
        commodity = new Commodity(gold(1).withMaxStackSize(16));
        Inventory inventory = inventoryOf(null, null, null, null);

        operator.give(inventory, 40);

        assertArrayEquals(new int[] {16, 16, 8}, amounts(stacksAddedTo(inventory)));
    }

    @Test
    void givesAnAmountThatFitsExactly() {
        Inventory inventory = inventoryOf(gold(10), null);

        operator.give(inventory, 54 + 64);

        assertEquals(54 + 64, Arrays.stream(amounts(stacksAddedTo(inventory))).sum());
    }

    @Test
    void givesNothingWhenTheAmountDoesNotFit() {
        Inventory inventory = inventoryOf(gold(10), null);

        assertThrows(IllegalStateException.class, () -> operator.give(inventory, 54 + 64 + 1));

        verify(inventory, never()).addItem(any(ItemStack[].class));
    }

    @Test
    void takesBackWhatItAddedWhenBukkitReportsLeftovers() {
        Inventory inventory = inventoryOf(gold(10), null);
        when(inventory.addItem(any(ItemStack[].class))).thenAnswer(invocation -> {
            inventory.setItem(1, gold(20));
            return leftovers(gold(3), gold(7));
        });

        assertThrows(IllegalStateException.class, () -> operator.give(inventory, 30));

        assertEquals(10, operator.count(inventory));
    }

    @Test
    void reportsAnUnfinishedGiveWhenBukkitAddsNothing() {
        Inventory inventory = inventoryOf(gold(10), null);
        when(inventory.addItem(any(ItemStack[].class))).thenReturn(leftovers(gold(30)));

        assertThrows(IllegalStateException.class, () -> operator.give(inventory, 30));

        assertStorageAmounts(inventory, 10, 0);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void refusesToGiveLessThanOne(int amount) {
        Inventory inventory = inventoryOf(gold(10), null);

        assertThrows(IllegalArgumentException.class, () -> operator.give(inventory, amount));

        verify(inventory, never()).addItem(any(ItemStack[].class));
    }

    private static TestItemStack gold(int amount) {
        return new TestItemStack(Material.GOLD_INGOT, amount);
    }

    private static Inventory inventoryOf(ItemStack... storageSlots) {
        Inventory inventory = mock(Inventory.class);
        when(inventory.getStorageContents()).thenAnswer(invocation -> storageSlots.clone());
        when(inventory.getMaxStackSize()).thenReturn(64);
        doAnswer(invocation -> storageSlots[invocation.<Integer>getArgument(0)] = invocation.getArgument(1))
                .when(inventory).setItem(anyInt(), any());
        return inventory;
    }

    private static HashMap<Integer, ItemStack> leftovers(ItemStack... stacks) {
        HashMap<Integer, ItemStack> leftovers = new HashMap<>();
        for (int index = 0; index < stacks.length; index++) {
            leftovers.put(index, stacks[index]);
        }
        return leftovers;
    }

    private static ItemStack[] stacksAddedTo(Inventory inventory) {
        ArgumentCaptor<ItemStack[]> added = ArgumentCaptor.forClass(ItemStack[].class);
        verify(inventory).addItem(added.capture());
        return added.getValue();
    }

    private static void assertStorageAmounts(Inventory inventory, int... expected) {
        assertArrayEquals(expected, amounts(inventory.getStorageContents()));
    }

    private static int[] amounts(ItemStack[] stacks) {
        return Arrays.stream(stacks)
                .mapToInt(stack -> stack == null ? 0 : stack.getAmount())
                .toArray();
    }
}
