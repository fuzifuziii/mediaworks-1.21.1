package io.github.artynova.mediaworks.sound;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.Registries;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public class MediaworksSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(MediaworksAPI.MOD_ID, Registries.SOUND_EVENT);
    public static final RegistrySupplier<SoundEvent> PROJECTION_AMBIANCE = SOUNDS.register("astral.ambience", () -> SoundEvent.createVariableRangeEvent(id("astral.ambience")));
    public static final RegistrySupplier<SoundEvent> PROJECTION_RETURN = SOUNDS.register("astral.return", () -> SoundEvent.createVariableRangeEvent(id("astral.return")));

    public static void init() {
        SOUNDS.register();
    }
}
