package io.github.artynova.mediaworks.neoforge;

import at.petrak.hexcasting.forge.cap.HexCapabilities;
import io.github.artynova.mediaworks.interop.supplementaries.SackMediaHolder;
import io.github.artynova.mediaworks.misc.ShulkerBoxMediaHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public final class MediaworksCapabilities {
    public static void register(RegisterCapabilitiesEvent event) {
        for (var item : BuiltInRegistries.ITEM) {
            if (ShulkerBoxMediaHolder.isShulkerBox(item)) {
                event.registerItem(HexCapabilities.Item.MEDIA, (stack, context) -> new ShulkerBoxMediaHolder(stack), item);
            } else if (SackMediaHolder.isSack(item)) {
                event.registerItem(HexCapabilities.Item.MEDIA, (stack, context) -> new SackMediaHolder(stack), item);
            }
        }
    }

    private MediaworksCapabilities() { }
}
