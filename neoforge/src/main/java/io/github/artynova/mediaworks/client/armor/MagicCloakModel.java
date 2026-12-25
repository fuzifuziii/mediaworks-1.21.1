package io.github.artynova.mediaworks.client.armor;

import io.github.artynova.mediaworks.item.MagicCloakItem;
import net.minecraft.resources.ResourceLocation;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public final class MagicCloakModel extends DyeableArmorModel<MagicCloakItem> {
    @Override public ResourceLocation getModelResource(MagicCloakItem item) { return id("geo/magic_cloak.geo.json"); }
    @Override public ResourceLocation getTextureResource(MagicCloakItem item) { return id("textures/models/armor/magic_cloak.png"); }
    @Override public ResourceLocation getOverlayTextureResource(MagicCloakItem item) { return id("textures/models/armor/magic_cloak_overlay.png"); }
    @Override public ResourceLocation getAnimationResource(MagicCloakItem item) { return id("animations/magic_cloak.animation.json"); }
}
