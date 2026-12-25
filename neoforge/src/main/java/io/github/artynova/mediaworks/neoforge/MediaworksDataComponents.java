package io.github.artynova.mediaworks.neoforge;

import io.github.artynova.mediaworks.api.MediaworksAPI;
import io.github.artynova.mediaworks.item.CloakDatum;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class MediaworksDataComponents {
    public static final DeferredRegister<DataComponentType<?>> TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MediaworksAPI.MOD_ID);
    public static final Supplier<DataComponentType<CloakDatum>> CLOAK_DATUM = TYPES.register("cloak_datum",
            () -> DataComponentType.<CloakDatum>builder()
                    .persistent(CloakDatum.CODEC).networkSynchronized(CloakDatum.STREAM_CODEC).build());

    private MediaworksDataComponents() {}
}
