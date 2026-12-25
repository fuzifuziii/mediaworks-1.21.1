package io.github.artynova.mediaworks.networking.projection;

import io.github.artynova.mediaworks.networking.MediaworksPayload;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

// Proper server-authorized confirmation to remove the fake camera
public class EndProjectionS2CMsg implements MediaworksPayload {
    public static final Type<EndProjectionS2CMsg> TYPE = new Type<>(MediaworksAPI.id("projection/end_s2c"));
    @Override public Type<EndProjectionS2CMsg> type() { return TYPE; }
    public EndProjectionS2CMsg() {
    }

    public EndProjectionS2CMsg(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {

    }

    public void apply(IPayloadContext context) {
        context.enqueueWork(AstralProjectionClient::endProjection);
    }
}
