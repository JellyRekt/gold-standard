package com.jellyrekt.goldstandard.commodity;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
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
        int stackLimit = stackLimit(inventory, commodity);
        return Arrays.stream(inventory.getStorageContents())
                .mapToInt(slot -> room(slot, commodity, stackLimit))
                .sum();
    }

    private static int stackLimit(Inventory inventory, Commodity commodity) {
        return Math.min(inventory.getMaxStackSize(), commodity.maxStackSize());
    }

    private static int room(ItemStack slot, Commodity commodity, int stackLimit) {
        if (slot == null) {
            return stackLimit;
        }
        if (!commodity.matches(slot)) {
            return 0;
        }
        return Math.max(0, stackLimit - slot.getAmount());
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
        amountsLeftAfterRemoving(inventory, amount).forEach((slot, left) -> reduce(inventory, slot, left));
    }

    private static void requirePositive(int amount) {
        if (amount < 1) {
            throw new IllegalArgumentException(String.format("The amount must be at least 1, but is %d", amount));
        }
    }

    private Map<Integer, Integer> amountsLeftAfterRemoving(Inventory inventory, int amount) {
        Commodity commodity = commoditySupplier.get();
        ItemStack[] slots = inventory.getStorageContents();
        Map<Integer, Integer> amountsLeft = new HashMap<>();
        int remaining = amount;
        for (int slot = 0; slot < slots.length && remaining > 0; slot++) {
            if (commodity.matches(slots[slot])) {
                int taken = Math.min(remaining, slots[slot].getAmount());
                amountsLeft.put(slot, slots[slot].getAmount() - taken);
                remaining -= taken;
            }
        }
        if (remaining > 0) {
            throw new IllegalStateException(String.format(
                    "Can't remove %d of the commodity: the inventory holds %d", amount, amount - remaining));
        }
        return amountsLeft;
    }

    private static void reduce(Inventory inventory, int slot, int amountLeft) {
        if (amountLeft == 0) {
            inventory.setItem(slot, null);
            return;
        }
        // Not setItem: it cuts a stack down to the inventory's stack limit, which would destroy items.
        inventory.getItem(slot).setAmount(amountLeft);
    }

    /**
     * Gives all of the amount or none of it. This can throw even after a successful {@link #capacity}, if
     * the inventory changed in between.
     *
     * @throws IllegalStateException if the inventory can't take the whole amount
     * @throws IllegalArgumentException if the amount is below 1
     */
    public void give(Inventory inventory, int amount) {
        requirePositive(amount);
        // Not addItem: on Spigot 1.16.5 it silently drops items if the inventory's stack limit is below the item's.
        slotChangesToGive(inventory, amount).forEach(inventory::setItem);
    }

    private Map<Integer, ItemStack> slotChangesToGive(Inventory inventory, int amount) {
        Commodity commodity = commoditySupplier.get();
        int stackLimit = stackLimit(inventory, commodity);
        ItemStack[] slots = inventory.getStorageContents();
        Map<Integer, ItemStack> changes = new HashMap<>();
        int remaining = amount;
        for (int slot : occupiedSlotsFirst(slots)) {
            int added = Math.min(remaining, room(slots[slot], commodity, stackLimit));
            if (added > 0) {
                changes.put(slot, with(slots[slot], added, commodity));
                remaining -= added;
            }
        }
        if (remaining > 0) {
            throw new IllegalStateException(String.format(
                    "Can't give %d of the commodity: the inventory has room for %d", amount, amount - remaining));
        }
        return changes;
    }

    private static List<Integer> occupiedSlotsFirst(ItemStack[] slots) {
        return IntStream.range(0, slots.length)
                .boxed()
                .sorted(Comparator.comparing(slot -> slots[slot] == null))
                .collect(Collectors.toList());
    }

    private static ItemStack with(ItemStack slot, int added, Commodity commodity) {
        if (slot == null) {
            return commodity.stack(added);
        }
        ItemStack filled = slot.clone();
        filled.setAmount(slot.getAmount() + added);
        return filled;
    }
}
