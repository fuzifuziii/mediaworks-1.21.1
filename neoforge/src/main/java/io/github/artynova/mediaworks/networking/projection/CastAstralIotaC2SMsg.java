package io.github.artynova.mediaworks.networking.projection;

import io.github.artynova.mediaworks.networking.MediaworksPayload;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.logic.projection.AstralProjectionServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

/**
 * Sent when the client right-clicks while in projection,
 * requesting to evaluate the captured ravenmind iota.
 * The iota itself is only stored on the server.
 */
public class CastAstralIotaC2SMsg implements MediaworksPayload {
    public static final Type<CastAstralIotaC2SMsg> TYPE = new Type<>(MediaworksAPI.id("projection/cast"));
    @Override public Type<CastAstralIotaC2SMsg> type() { return TYPE; }
    public CastAstralIotaC2SMsg() {
    }

    public CastAstralIotaC2SMsg(FriendlyByteBuf buf) {
    }

    public void encode(FriendlyByteBuf buf) {

    }

    public void apply(IPayloadContext context) {
        context.enqueueWork(() -> AstralProjectionServer.evaluateIota((ServerPlayer) context.player()));
    }
}
