package io.github.artynova.mediaworks.mixin.cloak;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.artynova.mediaworks.casting.ExtendedCastingContext;
import io.github.artynova.mediaworks.util.HexUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = CastingEnvironment.class, priority = 10000)
public abstract class CastingContextMixin implements ExtendedCastingContext {
    @Unique
    private @Nullable ItemStack mediaworks$forcedCastingStack;
    @Unique
    private int mediaworks$reciprocationReps;

    @Unique
    @Override
    public @Nullable ItemStack mediaworks$getForcedCastingStack() {
        return mediaworks$forcedCastingStack;
    }

    @Unique
    @Override
    public void mediaworks$setForcedCastingStack(@Nullable ItemStack itemStack) {
        this.mediaworks$forcedCastingStack = itemStack;
    }

    @Override
    public int mediaworks$getReciprocationReps() {
        return mediaworks$reciprocationReps;
    }

    @Override
    public void mediaworks$setReciprocationReps(int reps) {
        this.mediaworks$reciprocationReps = reps;
    }

}
