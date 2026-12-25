package io.github.artynova.mediaworks.mixin.projection;

import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void overwriteFogPosition(Camera camera, FogRenderer.FogMode fogType, float viewDistance, boolean thickFog, float tickDelta, CallbackInfo ci) {
        if (AstralProjectionClient.isDissociated()) AstralProjectionClient.applyFogPosition(viewDistance, fogType);
    }

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void overwriteBaseColor(Camera camera, float tickDelta, ClientLevel world, int viewDistance, float skyDarkness, CallbackInfo ci) {
        if (AstralProjectionClient.isDissociated()) AstralProjectionClient.applyBaseColor();
    }

    @Inject(method = "levelFogColor", at = @At("TAIL"))
    private static void overwriteFogColor(CallbackInfo ci) {
        if (AstralProjectionClient.isDissociated()) AstralProjectionClient.applyFogColor();
    }
}
