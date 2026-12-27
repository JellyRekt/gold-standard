package com.jellyrekt.goldstandard.commodity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

class CommodityTests {

    private final TestItemStack example = new TestItemStack(Material.GOLD_INGOT, 1);
    private final Commodity commodity = new Commodity(example);

    @Test
    void matchesAStackSimilarToTheExample() {
        assertTrue(commodity.matches(new TestItemStack(Material.GOLD_INGOT, 5)));
    }

    @Test
    void doesNotMatchAStackThatDiffersFromTheExample() {
        assertFalse(commodity.matches(new TestItemStack(Material.IRON_INGOT, 1)));
        assertFalse(commodity.matches(new TestItemStack(Material.GOLD_INGOT, 1).named("Event Token")));
    }

    @Test
    void doesNotMatchAnEmptySlot() {
        assertFalse(commodity.matches(null));
    }

    @Test
    void makesStacksOfTheExampleItem() {
        ItemStack stack = commodity.stack(12);

        assertEquals(12, stack.getAmount());
        assertTrue(commodity.matches(stack));
    }

    @Test
    void makesAnIndependentStackEachTime() {
        commodity.stack(12).setType(Material.IRON_INGOT);

        assertEquals(Material.GOLD_INGOT, commodity.stack(12).getType());
    }

    @Test
    void ignoresLaterChangesToTheExample() {
        example.setType(Material.IRON_INGOT);

        assertEquals(Material.GOLD_INGOT, commodity.stack(1).getType());
    }

    @Test
    void usesTheExamplesOwnMaximumStackSize() {
        Commodity limited = new Commodity(new TestItemStack(Material.GOLD_INGOT, 1).withMaxStackSize(16));

        assertEquals(16, limited.maxStackSize());
    }
}
