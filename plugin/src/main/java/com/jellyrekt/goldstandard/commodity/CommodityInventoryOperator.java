package com.jellyrekt.goldstandard.commodity;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Works on the commodity in an inventory's storage slots, never its armor or offhand slots. Call it on
 * the server thread.
 */
public final class CommodityInventoryOperator {

    private final Supplier<Commodity> commoditySupplier;

    public CommodityInventoryOperator(Supplier<Commodity> commoditySupplier) {
        this.commoditySupplier = commoditySupplier;
    }

    public int count(Inventory inventory) {
        return Arrays.stream(inventory.getStorageContents())
                .filter(commoditySupplier.get()::matches)
                .mapToInt(ItemStack::getAmount)
                .sum();
    }

    public int capacity(Inventory inventory) {
        Commodity commodity = commoditySupplier.get();
        return Arrays.stream(inventory.getStorageContents())
                .mapToInt(slot -> room(slot, commodity))
                .sum();
    }

    private static int room(ItemStack slot, Commodity commodity) {
        if (slot == null) {
            return commodity.maxStackSize();
        }
        if (!commodity.matches(slot)) {
            return 0;
        }
        return Math.max(0, commodity.maxStackSize() - slot.getAmount());
    }

    /**
     * Removes all of the amount or none of it. This can throw even after a successful {@link #count}, if
     * the inventory changed in between.
     *
     * @throws IllegalStateException if the inventory holds less than the amount
     * @throws IllegalArgumentException if the amount is below 1
     */
    public void remove(Inventory inventory, int amount) {
        requirePositive(amount);
        slotChangesToRemove(inventory, amount).forEach(inventory::setItem);
    }

    private static void requirePositive(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException(String.format("The amount must be at least 1, but is %d", amount));
        }
    }

    private Map<Integer, ItemStack> slotChangesToRemove(Inventory inventory, int amount) {
        Commodity commodity = commoditySupplier.get();
        ItemStack[] slots = inventory.getStorageContents();
        Map<Integer, ItemStack> changes = new HashMap<>();
        int remaining = amount;
        for (int slot = 0; slot < slots.length && remaining > 0; slot++) {
            if (commodity.matches(slots[slot])) {
                int taken = Math.min(remaining, slots[slot].getAmount());
                changes.put(slot, without(slots[slot], taken));
                remaining -= taken;
            }
        }
        if (remaining > 0) {
            throw new IllegalStateException(String.format(
                    "Can't remove %d of the commodity: the inventory holds %d", amount, amount - remaining));
        }
        return changes;
    }

    private static ItemStack without(ItemStack stack, int taken) {
        if (taken == stack.getAmount()) {
            return null;
        }
        ItemStack reduced = stack.clone();
        reduced.setAmount(stack.getAmount() - taken);
        return reduced;
    }
}
