package io.github.artynova.mediaworks.util;

import at.petrak.hexcasting.api.player.Sentinel;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import io.github.artynova.mediaworks.casting.ExtendedCastingContext;
import io.github.artynova.mediaworks.enchantment.LocaleMagnificationEnchantment;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class HexUtils {
    public static final double DEFAULT_AMBIT = 32.0;

    public static double getAmbitRadius(Player player) {
        return DEFAULT_AMBIT + LocaleMagnificationEnchantment.getAmbitIncrease(player);
    }

    /**
     * Helper method to find whether a vector is or is not within caster's ambit
     * without needing to create a new casting context.
     */
    public static boolean isInAmbit(Vec3 vec, ServerPlayer caster) {
        if (vec.distanceToSqr(caster.getEyePosition()) <= Mth.square(getAmbitRadius(caster))) return true;
        Sentinel sentinel = IXplatAbstractions.INSTANCE.getSentinel(caster);
        return sentinel != null && sentinel.extendsRange() && caster.serverLevel().dimension().equals(sentinel.dimension()) && vec.distanceToSqr(sentinel.position()) < 256.0;
    }

    public static List<Iota> decompose(ListIota listIota) {
        List<Iota> res = new ArrayList<>();
        for (Iota iota : listIota.getList()) res.add(iota);
        return res;
    }

    public static Vec3 smartRaycast(double ambit, @NotNull Vec3 origin, @NotNull Vec3 look) {
        return origin.add(look.normalize().scale(ambit));
    }

    /**
     * Wraps the cast from {@link CastingEnvironment} to {@link ExtendedCastingContext} because we know
     * the cast is always possible, even if the IDE doesn't.
     */
    public static ExtendedCastingContext extend(CastingEnvironment castingContext) {
        return (ExtendedCastingContext) (Object) castingContext;
    }
}
