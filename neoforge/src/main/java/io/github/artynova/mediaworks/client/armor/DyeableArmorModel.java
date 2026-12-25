package io.github.artynova.mediaworks.client.armor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.model.GeoModel;

public abstract class DyeableArmorModel<T extends ArmorItem & GeoItem> extends GeoModel<T> {
    public abstract ResourceLocation getOverlayTextureResource(T object);
}
