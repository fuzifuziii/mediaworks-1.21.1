package io.github.artynova.mediaworks.mixin.cloak;

import io.github.artynova.mediaworks.enchantment.MediaShieldEnchantment;
import io.github.artynova.mediaworks.enchantment.ReciprocationEnchantment;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

@Mixin(Player.class)
public abstract class PlayerEntityMixin {
    // NeoForge reads damage from the current container after checking invulnerability.
    // Apply the shield once, before the first armor calculation, including nested hits.
    @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Ljava/util/Stack;peek()Ljava/lang/Object;", ordinal = 0))
    private Object modifyIncomingDamage(Object current) {
        DamageContainer damage = (DamageContainer) current;
        if (!damage.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) {
            damage.setNewDamage(MediaShieldEnchantment.processIncomingDamage((Player) (Object) this, damage.getNewDamage()));
        }
        return current;
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void captureReturn(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) ReciprocationEnchantment.processPlayerHurt(source, (Player) (Object) this);
    }

}
