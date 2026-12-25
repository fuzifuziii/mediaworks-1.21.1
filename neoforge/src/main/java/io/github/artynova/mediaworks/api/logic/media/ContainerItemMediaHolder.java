package io.github.artynova.mediaworks.api.logic.media;

import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.utils.MediaHelper;
import io.github.artynova.mediaworks.util.MediaUtils;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * A cross-platform media holder that performs its functions based on items
 * stored within a container item, e.g. a shulker box, or perhaps some sort of modded backpack.
 */
public abstract class ContainerItemMediaHolder implements ADMediaHolder {
    public static final int PRIORITY = 500; // containers are only considered when all directly accessible media is exhausted
    protected ItemStack stack;

    public ContainerItemMediaHolder(ItemStack stack) {
        this.stack = stack;
    }

    /**
     * Core method of the {@link ContainerItemMediaHolder} class,
     * retrieves the item stacks stored in the base container.
     * <br/>
     * The returned list is later used to update the inventory after withdrawing.
     *
     * @return Item stacks for all inventory slots in order, including empty stacks ({@link ItemStack#EMPTY}).
     */
    protected abstract List<ItemStack> getInventory();

    /**
     * Core method of the {@link ContainerItemMediaHolder} class,
     * stores the item stack in the inventory.
     * <br/>
     * Number of elements is guaranteed to be the same as in the inventory returned by {@link #getInventory()}
     * in the same operation.
     *
     * @param inventory The new inventory item stacks inventory, in order of slots, with {@link ItemStack#EMPTY} for empty slots.
     */
    protected abstract void setInventory(List<ItemStack> inventory);

    public ItemStack getStack() {
        return stack;
    }

    @Override
    public long getMedia() {
        return withdrawMedia(-1, true);
    }

    @Override
    public void setMedia(long media) {
        // non-op, media is changed by inserting and removing items via container's preferred method
    }

    @Override
    public long getMaxMedia() {
        return getMedia();
    }

    @Override
    public boolean canRecharge() {
        return false;
    }

    @Override
    public boolean canProvide() {
        return true;
    }

    @Override
    public int getConsumptionPriority() {
        return PRIORITY;
    }

    @Override
    public boolean canConstructBattery() {
        return false;
    }

    @Override
    public long withdrawMedia(long cost, boolean simulate) {
        if (cost == 0) return 0;
        long extracted = 0;
        List<ItemStack> inventory = getInventory();
        List<ADMediaHolder> holders = MediaUtils.collectMediaHolders(inventory);
        for (ADMediaHolder holder : holders) {
            long request = cost < 0 ? -1 : cost - extracted;
            long amount = Math.max(0, MediaHelper.extractMedia(holder, request, false, simulate));
            extracted += Math.min(amount, Long.MAX_VALUE - extracted);
            if (cost >= 0 && extracted >= cost) break;
        }
        if (!simulate && extracted > 0)
            setInventory(inventory); // stacks themselves are updated by holders, so all we need to do is update the container's stack
        return extracted;
    }

    // insertMedia is fine: it becomes a non-op since getMedia() and getMaxMedia() return the same value
}
