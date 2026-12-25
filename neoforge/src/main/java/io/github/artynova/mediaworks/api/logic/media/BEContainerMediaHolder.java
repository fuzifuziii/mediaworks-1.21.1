package io.github.artynova.mediaworks.api.logic.media;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import java.util.List;
import java.util.function.IntSupplier;

/** Item-contained inventories use components, never legacy BlockEntityTag NBT. */
public class BEContainerMediaHolder extends ContainerItemMediaHolder {
    private final IntSupplier inventorySizeSupplier;

    public BEContainerMediaHolder(ItemStack stack, IntSupplier inventorySizeSupplier) {
        super(stack);
        this.inventorySizeSupplier = inventorySizeSupplier;
    }

    @Override protected List<ItemStack> getInventory() {
        var contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        NonNullList<ItemStack> inventory = NonNullList.withSize(Math.max(contents.getSlots(), inventorySizeSupplier.getAsInt()), ItemStack.EMPTY);
        contents.copyInto(inventory);
        return inventory;
    }

    @Override protected void setInventory(List<ItemStack> inventory) {
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(inventory));
    }
}
