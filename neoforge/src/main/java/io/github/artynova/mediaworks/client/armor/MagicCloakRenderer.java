package io.github.artynova.mediaworks.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.artynova.mediaworks.item.MagicCloakItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.Color;

public final class MagicCloakRenderer extends GeoArmorRenderer<MagicCloakItem> {
    public MagicCloakRenderer() {
        super(new MagicCloakModel());
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MagicCloakItem item, BakedGeoModel model, RenderType renderType,
                               MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int light, int overlay) {
                var texture = ((MagicCloakModel) getGeoModel()).getOverlayTextureResource(item);
                var layer = ArmorLayersCulled.getArmorCutoutCull(texture);
                getRenderer().reRender(model, pose, buffers, item, layer, buffers.getBuffer(layer),
                        partialTick, light, overlay, 0xFFFFFFFF);
            }
        });
    }

    @Override protected void applyBoneVisibilityBySlot(EquipmentSlot slot) {
        super.applyBoneVisibilityBySlot(slot);
        if (slot == EquipmentSlot.HEAD) {
            setBoneVisible(head, true);
            setBoneVisible(body, true);
        }
    }

    @Override public RenderType getRenderType(MagicCloakItem item, ResourceLocation texture,
                                              MultiBufferSource buffers, float partialTick) {
        return ArmorLayersCulled.getArmorCutoutCull(texture);
    }

    @Override public Color getRenderColor(MagicCloakItem item, float partialTick, int light) {
        return Color.ofOpaque(item.getColor(getCurrentStack()));
    }
}
