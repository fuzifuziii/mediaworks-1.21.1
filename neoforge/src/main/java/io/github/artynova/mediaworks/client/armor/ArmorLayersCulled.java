package io.github.artynova.mediaworks.client.armor;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import java.util.function.Function;

/** Armor cutout with culling enabled for the cloak's double-sided geometry. */
public abstract class ArmorLayersCulled extends RenderType {
    private ArmorLayersCulled(String name, com.mojang.blaze3d.vertex.VertexFormat format,
                             VertexFormat.Mode mode, int size, boolean crumbling, boolean sorted,
                             Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sorted, setup, clear);
    }
    private static final Function<ResourceLocation, RenderType> CUTOUT = Util.memoize(texture ->
            create("mediaworks_armor_cutout_cull", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                    256, true, false, CompositeState.builder()
                            .setShaderState(RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER)
                            .setTextureState(new TextureStateShard(texture, false, false))
                            .setCullState(CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                            .setLayeringState(VIEW_OFFSET_Z_LAYERING).createCompositeState(true)));
    public static RenderType getArmorCutoutCull(ResourceLocation texture) { return CUTOUT.apply(texture); }
    private static final RenderType GLINT_CULL = create("mediaworks_armor_entity_glint_cull",
            DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 1536,
            CompositeState.builder().setShaderState(RENDERTYPE_ARMOR_ENTITY_GLINT_SHADER)
                    .setTextureState(new TextureStateShard(ItemRenderer.ENCHANTED_GLINT_ENTITY, true, false))
                    .setWriteMaskState(COLOR_WRITE).setCullState(CULL).setDepthTestState(EQUAL_DEPTH_TEST)
                    .setTransparencyState(GLINT_TRANSPARENCY).setTexturingState(ENTITY_GLINT_TEXTURING)
                    .setLayeringState(VIEW_OFFSET_Z_LAYERING).createCompositeState(false));
    public static RenderType getArmorEntityGlintCull() { return GLINT_CULL; }
    public static VertexConsumer getArmorGlintConsumer(MultiBufferSource buffers, RenderType layer, boolean solid, boolean glint) {
        return glint ? VertexMultiConsumer.create(buffers.getBuffer(GLINT_CULL), buffers.getBuffer(layer))
                : buffers.getBuffer(layer);
    }
}
