package io.github.artynova.mediaworks.mixin.macula;

import io.github.artynova.mediaworks.client.macula.MaculaClient;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Using a mixin because Macula is a separate kind of hud that should render
 * above normal hud.
 */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private void renderMacula(Gui gui, GuiGraphics graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        original.call(gui, graphics, deltaTracker);
        graphics.flush();
        MaculaClient.render(graphics.pose(), deltaTracker.getGameTimeDeltaPartialTick(false));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void tickMacula(CallbackInfo ci) {
        MaculaClient.tick();
    }

    @Inject(method = "resize", at = @At("TAIL"))
    private void notifyAboutResize(int width, int height, CallbackInfo ci) {
        if (Minecraft.getInstance().level != null) MaculaClient.sendDimensions();
    }
}
