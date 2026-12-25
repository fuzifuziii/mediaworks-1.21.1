package io.github.artynova.mediaworks.mixin.projection;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class WorldRendererMixin {
    @Final
    @Shadow
    private RenderBuffers renderBuffers;

    @Inject(method = "renderLevel", at = @At(value = "CONSTANT", args = "stringValue=blockentities", ordinal = 0))
    private void renderAstralSelf(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (AstralProjectionClient.isDissociated()) {
            PoseStack matrices = new PoseStack();
            // renderLevel has already applied frustumMatrix to the model-view
            // stack; entity poses, like vanilla's local PoseStack, start at identity.
            AstralProjectionClient.renderAstralBody(matrices, (LevelRenderer) (Object) this, camera,
                    deltaTracker.getGameTimeDeltaPartialTick(false), renderBuffers.bufferSource());
        }
    }

    // NeoForge's renderLevel already renders the local player when it is not
    // the camera entity. The old camera.getEntity ordinal hack is unnecessary.

    @ModifyExpressionValue(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSpectator()Z"))
    private boolean disableCulling(boolean previous) {
        if (AstralProjectionClient.isDissociated()) return true;
        return previous;
    }

    @ModifyExpressionValue(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doesMobEffectBlockSky(Lnet/minecraft/client/Camera;)Z"))
    private boolean disableSky(boolean previous) {
        if (AstralProjectionClient.isDissociated()) return true;
        return previous;
    }
}
