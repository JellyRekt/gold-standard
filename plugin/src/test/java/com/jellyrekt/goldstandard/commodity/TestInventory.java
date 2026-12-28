package com.jellyrekt.goldstandard.commodity;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public final class TestInventory {

    private TestInventory() {
    }

    public static Inventory of(ItemStack... storageSlots) {
        return stub(mock(Inventory.class), storageSlots);
    }

    public static PlayerInventory playerInventoryOf(ItemStack... storageSlots) {
        return stub(mock(PlayerInventory.class), storageSlots);
    }

    private static <T extends Inventory> T stub(T inventory, ItemStack[] storageSlots) {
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
}
