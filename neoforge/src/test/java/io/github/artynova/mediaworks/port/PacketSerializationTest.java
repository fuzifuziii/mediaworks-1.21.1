package io.github.artynova.mediaworks.port;

import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.artynova.mediaworks.logic.projection.AstralPosition;
import io.github.artynova.mediaworks.networking.NbtCompoundMsg;
import io.github.artynova.mediaworks.networking.projection.AstralPositionMsg;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class PacketSerializationTest {
    @Test
    void astralPacketPreservesCoordinatesAndAngles() {
        var original = new AstralPosition(new Vec3(-30000000.125, 64.75, 0.03125), -179.5f, 89.25f);
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new PositionPacket(original).encode(buffer);
            assertEquals(32, buffer.readableBytes());
            assertEquals(original, new PositionPacket(buffer).position());
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }

    @Test
    void compoundPacketRoundTripsNestedData() {
        var nested = new CompoundTag();
        nested.putString("text", "Макула / Visage");
        var original = new CompoundTag();
        original.put("nested", nested);
        original.putLong("media", (long) Integer.MAX_VALUE + 42);
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new CompoundPacket(original).encode(buffer);
            assertEquals(original, new CompoundPacket(buffer).data());
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }

    @Test
    void missingCompoundIsRejectedDuringDecode() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeNbt(null);
            assertThrows(NullPointerException.class, () -> new CompoundPacket(buffer));
        } finally {
            buffer.release();
        }
    }

    private static final class PositionPacket extends AstralPositionMsg {
        PositionPacket(AstralPosition position) { super(position); }
        PositionPacket(FriendlyByteBuf buffer) { super(buffer); }
        AstralPosition position() { return data; }
        @Override public void apply(IPayloadContext context) { }
    }

    private static final class CompoundPacket extends NbtCompoundMsg {
        CompoundPacket(CompoundTag tag) { super(tag); }
        CompoundPacket(FriendlyByteBuf buffer) { super(buffer); }
        CompoundTag data() { return compound; }
        @Override public void apply(IPayloadContext context) { }
    }
}
