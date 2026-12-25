package io.github.artynova.mediaworks.client;

import io.github.artynova.mediaworks.client.armor.MagicCloakRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

/** This class is loaded only on the physical client. */
public final class MediaworksClientRegistration {
    public static GeoRenderProvider createCloakRenderProvider() {
        return new GeoRenderProvider() {
            private MagicCloakRenderer renderer;

            @Override public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(T entity, ItemStack stack,
                    EquipmentSlot slot, HumanoidModel<T> original) {
                if (renderer == null) renderer = new MagicCloakRenderer();
                // GeckoLib prepares the renderer with buffers and animation state.
                return renderer;
            }
        };
    }

    private MediaworksClientRegistration() { }
}
