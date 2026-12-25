package io.github.artynova.mediaworks.networking;

import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import io.github.artynova.mediaworks.client.util.RenderUtils;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Registry-aware codecs are required for the pigment's ItemStack component data.
public class SpawnHexParticlesS2CMsg implements CustomPacketPayload {
    public static final Type<SpawnHexParticlesS2CMsg> TYPE = new Type<>(MediaworksAPI.id("hex_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SpawnHexParticlesS2CMsg> STREAM_CODEC = StreamCodec.composite(
            ParticleSpray.getSTREAM_CODEC(), message -> message.spray,
            FrozenPigment.STREAM_CODEC, message -> message.colorizer,
            SpawnHexParticlesS2CMsg::new);
    private final ParticleSpray spray;
    private final FrozenPigment colorizer;

    public SpawnHexParticlesS2CMsg(ParticleSpray spray, FrozenPigment colorizer) {
        this.spray = spray;
        this.colorizer = colorizer;
    }

    @Override
    public Type<SpawnHexParticlesS2CMsg> type() {
        return TYPE;
    }

    public void apply(IPayloadContext context) {
        context.enqueueWork(() -> RenderUtils.renderHexParticleSpray(spray, colorizer));
    }
}
