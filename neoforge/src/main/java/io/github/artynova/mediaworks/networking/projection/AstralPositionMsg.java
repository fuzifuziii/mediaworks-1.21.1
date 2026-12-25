package io.github.artynova.mediaworks.networking.projection;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.logic.projection.AstralPosition;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public abstract class AstralPositionMsg {
    protected final AstralPosition data;

    public AstralPositionMsg(AstralPosition data) {
        this.data = data;
    }

    public AstralPositionMsg(FriendlyByteBuf buf) {
        this(new AstralPosition(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readFloat()));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeDouble(data.coordinates().x);
        buf.writeDouble(data.coordinates().y);
        buf.writeDouble(data.coordinates().z);
        buf.writeFloat(data.yaw());
        buf.writeFloat(data.pitch());
    }

    public abstract void apply(IPayloadContext context);
}
