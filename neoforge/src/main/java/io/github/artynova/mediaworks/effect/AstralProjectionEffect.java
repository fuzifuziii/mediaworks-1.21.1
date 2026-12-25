package io.github.artynova.mediaworks.effect;

import io.github.artynova.mediaworks.logic.projection.AstralProjectionServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.server.level.ServerPlayer;

public class AstralProjectionEffect extends MobEffect {
    public static final int COLOR = 0xFF_65518A;

    public AstralProjectionEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public void onEffectStarted(LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        if (entity instanceof ServerPlayer serverPlayer) {
            AstralProjectionServer.startProjection(serverPlayer);
        }
    }

}
