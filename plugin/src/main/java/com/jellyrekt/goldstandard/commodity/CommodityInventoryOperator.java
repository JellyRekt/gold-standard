package com.jellyrekt.goldstandard.commodity;

import java.util.Arrays;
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
}
