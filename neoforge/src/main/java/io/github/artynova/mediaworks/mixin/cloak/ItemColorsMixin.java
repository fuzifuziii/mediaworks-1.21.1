package io.github.artynova.mediaworks.mixin.cloak;

import io.github.artynova.mediaworks.item.MediaworksItems;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.world.item.component.DyedItemColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemColors.class)
public class ItemColorsMixin {
    @Inject(method = "createDefault", at = @At("RETURN"))
    private static void registerCloakColors(BlockColors blockColors, CallbackInfoReturnable<ItemColors> cir) {
        cir.getReturnValue().register((stack, tintIndex) -> tintIndex > 0 ? -1 : DyedItemColor.getOrDefault(stack, io.github.artynova.mediaworks.item.MagicCloakItem.DEFAULT_COLOR), MediaworksItems.MAGIC_CLOAK.get());
    }
}
