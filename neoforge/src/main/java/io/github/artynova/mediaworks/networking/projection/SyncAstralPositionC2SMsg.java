package io.github.artynova.mediaworks.networking.projection;

import io.github.artynova.mediaworks.networking.MediaworksPayload;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.logic.projection.AstralPosition;
import io.github.artynova.mediaworks.logic.projection.AstralProjectionServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

public class SyncAstralPositionC2SMsg extends AstralPositionMsg implements MediaworksPayload {
    public static final Type<SyncAstralPositionC2SMsg> TYPE = new Type<>(MediaworksAPI.id("projection/position_c2s"));
    @Override public Type<SyncAstralPositionC2SMsg> type() { return TYPE; }
    public SyncAstralPositionC2SMsg(AstralPosition data) {
        super(data);
    }

    public SyncAstralPositionC2SMsg(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void apply(IPayloadContext context) {
        context.enqueueWork(() -> AstralProjectionServer.syncFromClient((ServerPlayer) context.player(), data));
    }
}
