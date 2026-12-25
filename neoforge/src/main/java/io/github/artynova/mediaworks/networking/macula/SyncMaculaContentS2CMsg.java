package io.github.artynova.mediaworks.networking.macula;

import io.github.artynova.mediaworks.networking.MediaworksPayload;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.client.macula.MaculaClient;
import io.github.artynova.mediaworks.logic.macula.Macula;
import io.github.artynova.mediaworks.networking.NbtCompoundMsg;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

public class SyncMaculaContentS2CMsg extends NbtCompoundMsg implements MediaworksPayload {
    public static final Type<SyncMaculaContentS2CMsg> TYPE = new Type<>(MediaworksAPI.id("macula/content"));
    @Override public Type<SyncMaculaContentS2CMsg> type() { return TYPE; }
    public SyncMaculaContentS2CMsg(Macula macula) {
        super(wrapMacula(macula));
    }

    public SyncMaculaContentS2CMsg(FriendlyByteBuf buf) {
        super(buf);
    }

    private static CompoundTag wrapMacula(Macula macula) {
        CompoundTag compound = new CompoundTag();
        macula.writeToNbt(compound);
        return compound;
    }

    @Override
    public void apply(IPayloadContext context) {
        context.enqueueWork(() -> MaculaClient.syncFromServer(compound));
    }
}
