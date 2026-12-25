package io.github.artynova.mediaworks.item;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.artynova.mediaworks.MediaworksAbstractions;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.Registries;

public class MediaworksItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(MediaworksAPI.MOD_ID, Registries.ITEM);
    public static final RegistrySupplier<ArmorItem> MAGIC_CLOAK = ITEMS.register("magic_cloak", MediaworksAbstractions::makeMagicCloakItem);


    public static void init() {
        ITEMS.register();

        MagicCloakItem.initPackagedHexDiscovery();

    }
}
