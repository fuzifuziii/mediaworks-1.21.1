package io.github.artynova.mediaworks.mixin.cloak;

import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.common.casting.actions.raycast.OpBlockAxisRaycast;
import at.petrak.hexcasting.common.casting.actions.raycast.OpBlockRaycast;
import at.petrak.hexcasting.common.casting.actions.raycast.OpEntityRaycast;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.artynova.mediaworks.util.HexUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin({OpBlockAxisRaycast.class, OpBlockRaycast.class, OpEntityRaycast.class})
public class RaycastFixerMixin {
    @WrapOperation(method = "execute", remap = false, at = @At(value = "INVOKE", target = "Lat/petrak/hexcasting/api/casting/castables/Action$Companion;raycastEnd(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 replaceRaycast(Action.Companion instance, Vec3 origin, Vec3 look, Operation<Vec3> original,
                               @Local(argsOnly = true) CastingEnvironment environment) {
        if (!(environment instanceof at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv playerEnvironment))
            return original.call(instance, origin, look);
        double ambit = playerEnvironment.getAmbitRadius();
        // as a bare minimum compatibility in case some other addon also hacks into the ambit,
        // use default method when our functionality cannot detect ambit extensions
        if (ambit == HexUtils.DEFAULT_AMBIT) return original.call(instance, origin, look);
        return HexUtils.smartRaycast(ambit, origin, look);
    }
}
