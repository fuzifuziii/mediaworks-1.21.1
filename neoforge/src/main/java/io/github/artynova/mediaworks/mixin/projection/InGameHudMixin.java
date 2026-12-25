package io.github.artynova.mediaworks.mixin.projection;

import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hotbar hiding in particular is heavily based on that in Spirit Walker.
 */
@Mixin(Gui.class)
public class InGameHudMixin {
    @Unique
    private static final int MAX_HOTBAR_TIME = 30;
    @Unique
    private int mediaworks$hotbarTime = 0;

    @Inject(method = "getCameraPlayer", at = @At("HEAD"), cancellable = true)
    private void injectPlayerBody(CallbackInfoReturnable<Player> cir) {
        if (AstralProjectionClient.isDissociated()) cir.setReturnValue(Minecraft.getInstance().player);
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void updateHotbarOffset(CallbackInfo ci) {
        if (AstralProjectionClient.isDissociated()) mediaworks$hotbarTime++;
        else mediaworks$hotbarTime--;
        mediaworks$hotbarTime = Mth.clamp(mediaworks$hotbarTime, 0, MAX_HOTBAR_TIME);
    }

    @WrapMethod(method = "renderItemHotbar")
    private void translateHotbar(GuiGraphics graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(0, mediaworks$hotbarTime, 0);
            original.call(graphics, deltaTracker);
        } finally {
            graphics.pose().popPose();
        }
    }
}
