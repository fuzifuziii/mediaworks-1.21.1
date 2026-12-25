package io.github.artynova.mediaworks.mixin.cloak;

import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.artynova.mediaworks.casting.CloakCastEnvironment;
import io.github.artynova.mediaworks.casting.DamageSourceReciprocationOvercast;
import io.github.artynova.mediaworks.casting.ExtendedCastingContext;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerBasedCastEnv.class)
public abstract class CastingHarnessMixin {
    @WrapOperation(method = "extractMediaFromInventory", at = @At(value = "INVOKE",
            target = "Lat/petrak/hexcasting/api/casting/mishaps/Mishap;trulyHurt(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private void mediaworks$trackOvercast(LivingEntity entity, DamageSource source, float damage, Operation<Void> original) {
        if ((Object) this instanceof CloakCastEnvironment) {
            int reps = ((ExtendedCastingContext) this).mediaworks$getReciprocationReps();
            source = new DamageSourceReciprocationOvercast(source, reps + 1);
        }
        original.call(entity, source, damage);
    }
}
