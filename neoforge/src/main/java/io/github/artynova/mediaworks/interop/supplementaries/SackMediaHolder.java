package io.github.artynova.mediaworks.interop.supplementaries;

import io.github.artynova.mediaworks.api.logic.media.BEContainerMediaHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Funnily enough, this does not even need any of the Supplementaries code.
 */
public class SackMediaHolder extends BEContainerMediaHolder {
    public static final ResourceLocation SACK_ID = ResourceLocation.fromNamespaceAndPath(SupplementariesInterop.MOD_ID, "sack");
    public static final int INVENTORY_SIZE = 9;

    public SackMediaHolder(ItemStack stack) {
        super(stack, () -> INVENTORY_SIZE);
    }

    public static boolean isSack(Item item) {
        return SACK_ID.equals(BuiltInRegistries.ITEM.getKey(item));
    }
}
