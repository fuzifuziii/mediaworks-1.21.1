package io.github.artynova.mediaworks.item;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Keep the component value server-safe: NeoForge reflects over its public methods
 * to check equals/hashCode, while Hex 0.12 pre-64 exposes Font on Iota itself.
 * The payload still uses Hex's standard codecs and holder capabilities.
 */
public record CloakDatum(Iota iota) {
    public static final Codec<CloakDatum> CODEC = IotaType.TYPED_CODEC.xmap(CloakDatum::new, CloakDatum::iota);
    public static final StreamCodec<RegistryFriendlyByteBuf, CloakDatum> STREAM_CODEC =
            IotaType.TYPED_STREAM_CODEC.map(CloakDatum::new, CloakDatum::iota);

    public CloakDatum {
        java.util.Objects.requireNonNull(iota, "iota");
    }
}
