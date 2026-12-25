package io.github.artynova.mediaworks.mixin.projection;

import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import io.github.artynova.mediaworks.client.projection.ShaderLoader;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow
    public abstract Minecraft getMinecraft();

    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void cancelHandRendering(Camera camera, float tickDelta, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (AstralProjectionClient.isDissociated()) {
            ci.cancel();
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private void applyOverlay(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        if (AstralProjectionClient.isDissociated()) {
            AstralProjectionClient.renderOverlay(new PoseStack());
        }
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V"))
    private void applyShader(GameRenderer renderer, DeltaTracker deltaTracker, Operation<Void> original) {
        original.call(renderer, deltaTracker);
        if (AstralProjectionClient.isDissociated()) {
            AstralProjectionClient.renderShader(deltaTracker.getGameTimeDeltaPartialTick(false));
            getMinecraft().getMainRenderTarget().bindWrite(true); // keep menus out of the projection shader
        }
    }

    @Inject(method = "resize", at = @At(value = "TAIL"))
    private void onResized(int width, int height, CallbackInfo ci) {
        ShaderLoader.setupShaderDimensions(width, height);
    }
}
