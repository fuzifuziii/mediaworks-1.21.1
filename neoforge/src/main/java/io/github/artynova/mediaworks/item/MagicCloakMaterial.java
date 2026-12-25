package io.github.artynova.mediaworks.item;

import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class MagicCloakMaterial {
    public static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, MediaworksAPI.MOD_ID);
    public static final Supplier<Holder<ArmorMaterial>> CLOAK = MATERIALS.register("magic_cloak", () ->
            new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 0), 25,
                    SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(MediaworksAPI.id("magic_cloak"))), 0, 0))::getDelegate;

    private MagicCloakMaterial() {}
}
