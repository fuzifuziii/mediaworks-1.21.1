package io.github.artynova.mediaworks.networking.projection;

import io.github.artynova.mediaworks.networking.MediaworksPayload;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import io.github.artynova.mediaworks.logic.projection.AstralPosition;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

/**
 * If this message comes in while the client is not dissociated,
 * it is treated as a command to dissociate and supplies the initial camera location.
 */
public class SyncAstralPositionS2CMsg extends AstralPositionMsg implements MediaworksPayload {
    public static final Type<SyncAstralPositionS2CMsg> TYPE = new Type<>(MediaworksAPI.id("projection/position_s2c"));
    @Override public Type<SyncAstralPositionS2CMsg> type() { return TYPE; }
    public SyncAstralPositionS2CMsg(AstralPosition data) {
        super(data);
    }

    public SyncAstralPositionS2CMsg(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void apply(IPayloadContext context) {
        context.enqueueWork(() -> AstralProjectionClient.syncFromServer(data));
    }
}
