package io.github.artynova.mediaworks.effect;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.registries.Registries;

public class MediaworksEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(MediaworksAPI.MOD_ID, Registries.MOB_EFFECT);
    public static final RegistrySupplier<MobEffect> ASTRAL_PROJECTION = EFFECTS.register("astral_projection", AstralProjectionEffect::new);

    public static net.minecraft.core.Holder<MobEffect> projection() {
        return net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(ASTRAL_PROJECTION.get());
    }

    public static void init() {
        EFFECTS.register();
    }
}
