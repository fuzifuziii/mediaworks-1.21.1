package io.github.artynova.mediaworks.networking;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Function;

public interface MediaworksPayload extends CustomPacketPayload {
    void encode(FriendlyByteBuf buffer);
    void apply(IPayloadContext context);

    static <T extends MediaworksPayload> StreamCodec<RegistryFriendlyByteBuf, T> codec(Function<FriendlyByteBuf, T> decoder) {
        return StreamCodec.of((buffer, message) -> message.encode(buffer), decoder::apply);
    }
}
