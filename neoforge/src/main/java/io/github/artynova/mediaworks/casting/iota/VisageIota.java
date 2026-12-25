package io.github.artynova.mediaworks.casting.iota;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import com.mojang.serialization.MapCodec;
import io.github.artynova.mediaworks.api.logic.macula.Visage;
import io.github.artynova.mediaworks.logic.macula.VisageSerializer;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class VisageIota extends Iota {
    public static final MapCodec<VisageIota> CODEC = CompoundTag.CODEC
            .xmap(VisageIota::deserialize, iota -> VisageSerializer.serializeVisage(iota.visage))
            .fieldOf("visage");
    public static final StreamCodec<RegistryFriendlyByteBuf, VisageIota> STREAM_CODEC =
            ByteBufCodecs.COMPOUND_TAG.<RegistryFriendlyByteBuf>cast()
                    .map(VisageIota::deserialize, iota -> VisageSerializer.serializeVisage(iota.visage));
    public static final IotaType<VisageIota> TYPE = new IotaType<>() {
        @Override public MapCodec<VisageIota> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, VisageIota> streamCodec() { return STREAM_CODEC; }
        @Override public int color() { return 0xFFFFAA00; }
    };

    private final Visage visage;

    public VisageIota(Visage visage) {
        super(() -> TYPE);
        this.visage = visage;
    }

    public static VisageIota deserialize(CompoundTag tag) {
        return new VisageIota(VisageSerializer.deserializeVisage(tag));
    }

    public Visage getVisage() { return visage; }
    @Override public Component display() { return visage.displayOnStack().withStyle(ChatFormatting.GOLD); }
    @Override public boolean isTruthy(CastingEnvironment env) { return true; }
    @Override protected boolean toleratesOther(Iota other) {
        return other instanceof VisageIota that && visage.equals(that.visage);
    }
    @Override public int hashCode() { return visage.hashCode(); }
}
