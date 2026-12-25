package io.github.artynova.mediaworks.mixin.cloak;


import io.github.artynova.mediaworks.client.armor.ArmorLayersCulled;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderBuffers.class)
public class BufferBuilderStorageMixin {
    @Inject(method = "put", at = @At("TAIL"))
    private static void assignCulledGlints(Object2ObjectLinkedOpenHashMap<RenderType, ByteBufferBuilder> builderStorage, RenderType layer, CallbackInfo ci) {
        if (layer == RenderType.armorEntityGlint()) {
            builderStorage.put(ArmorLayersCulled.getArmorEntityGlintCull(), new ByteBufferBuilder(ArmorLayersCulled.getArmorEntityGlintCull().bufferSize()));
        }
    }
}
