package com.jellyrekt.goldstandard.commodity;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

// Comparing two real stacks of the same material needs a running server's item factory. This one compares
// a name instead, standing in for all item data.
public class TestItemStack extends ItemStack {

    private final String name;
    private final int maxStackSize;

    public TestItemStack(Material material, int amount) {
        this(material, amount, "", material.getMaxStackSize());
    }

    private TestItemStack(Material material, int amount, String name, int maxStackSize) {
        super(material, amount);
        this.name = name;
        this.maxStackSize = maxStackSize;
    }

    public TestItemStack named(String name) {
        return new TestItemStack(getType(), getAmount(), name, maxStackSize);
    }

    public TestItemStack withMaxStackSize(int maxStackSize) {
        return new TestItemStack(getType(), getAmount(), name, maxStackSize);
    }

    @Override
    public int getMaxStackSize() {
        return maxStackSize;
    }

    @Override
    public boolean isSimilar(ItemStack stack) {
        if (stack instanceof TestItemStack other) {
            return getType() == other.getType() && name.equals(other.name);
        }
        return super.isSimilar(stack);
    }
}
