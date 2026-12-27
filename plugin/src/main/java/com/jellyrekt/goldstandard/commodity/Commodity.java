package com.jellyrekt.goldstandard.commodity;

import org.bukkit.inventory.ItemStack;

public final class Commodity {

    private final ItemStack example;

    public Commodity(ItemStack example) {
        this.example = example.clone();
    }

    public boolean matches(ItemStack stack) {
        return example.isSimilar(stack);
    }

    public ItemStack stack(int amount) {
        ItemStack stack = example.clone();
        stack.setAmount(amount);
        return stack;
    }

    public int maxStackSize() {
        return example.getMaxStackSize();
    }
}
