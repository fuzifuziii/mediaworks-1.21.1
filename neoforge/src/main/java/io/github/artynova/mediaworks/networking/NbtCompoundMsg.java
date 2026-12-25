package io.github.artynova.mediaworks.networking;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

/**
 * Message that carries an CompoundTag.
 * For cases when serialization / deserialization of the nbt needs extra data and is thus deferred.
 */
public abstract class NbtCompoundMsg {
    protected final CompoundTag compound;

    public NbtCompoundMsg(CompoundTag compound) {
        this.compound = compound;
    }

    public NbtCompoundMsg(FriendlyByteBuf buf) {
        this(java.util.Objects.requireNonNull(buf.readNbt(), "Missing packet NBT"));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeNbt(compound);
    }

    public abstract void apply(IPayloadContext context);
}
