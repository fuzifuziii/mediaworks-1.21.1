package io.github.artynova.mediaworks.mixin.cloak;

import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv;
import io.github.artynova.mediaworks.util.HexUtils;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerBasedCastEnv.class)
public abstract class PlayerCastingEnvironmentMixin {
    @Shadow @Final protected ServerPlayer caster;
    @Inject(method = "getAmbitRadius", at = @At("RETURN"), cancellable = true)
    private void mediaworks$extendAmbit(CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(cir.getReturnValue() + io.github.artynova.mediaworks.enchantment.LocaleMagnificationEnchantment.getAmbitIncrease(caster));
    }
}
