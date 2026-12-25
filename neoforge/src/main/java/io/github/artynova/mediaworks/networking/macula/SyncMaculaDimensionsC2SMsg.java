package io.github.artynova.mediaworks.networking.macula;

import io.github.artynova.mediaworks.networking.MediaworksPayload;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.logic.macula.MaculaServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

public class SyncMaculaDimensionsC2SMsg implements MediaworksPayload {
    public static final Type<SyncMaculaDimensionsC2SMsg> TYPE = new Type<>(MediaworksAPI.id("macula/dimensions"));
    @Override public Type<SyncMaculaDimensionsC2SMsg> type() { return TYPE; }
    private final int width;
    private final int height;

    public SyncMaculaDimensionsC2SMsg(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public SyncMaculaDimensionsC2SMsg(FriendlyByteBuf buf) {
        this(buf.readInt(), buf.readInt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(width);
        buf.writeInt(height);
    }

    public void apply(IPayloadContext context) {
        context.enqueueWork(() -> MaculaServer.syncDimensionsFromClient((ServerPlayer) context.player(), width, height));
    }
}
