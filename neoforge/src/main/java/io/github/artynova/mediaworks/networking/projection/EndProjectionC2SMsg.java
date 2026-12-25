package io.github.artynova.mediaworks.networking.projection;

import io.github.artynova.mediaworks.networking.MediaworksPayload;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.logic.projection.AstralProjectionServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

// Request for early state termination, sent after pressing the hotkey.
public class EndProjectionC2SMsg implements MediaworksPayload {
    public static final Type<EndProjectionC2SMsg> TYPE = new Type<>(MediaworksAPI.id("projection/end_c2s"));
    @Override public Type<EndProjectionC2SMsg> type() { return TYPE; }
    public EndProjectionC2SMsg() {
    }

    public EndProjectionC2SMsg(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {

    }

    public void apply(IPayloadContext context) {
        context.enqueueWork(() -> AstralProjectionServer.endProjectionEarly((ServerPlayer) context.player()));
    }
}
