package io.github.artynova.mediaworks.logic.projection;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import net.minecraft.nbt.NbtOps;
import io.github.artynova.mediaworks.util.NbtUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Helper class to abstract from serialization code in the actual {@link AstralProjection}.
 */
public class AstralDataSerializer {
    public static final String ASTRAL_POSITION_TAG = "astral_pos";
    public static final String ASTRAL_IOTA_TAG = "astral_iota";
    public static final String ASTRAL_ORIGIN_TAG = "astral_origin";

    public static void putPlayerAstralPosition(CompoundTag compound, @Nullable AstralPosition position) {
        if (position == null) {
            compound.remove(ASTRAL_POSITION_TAG);
            return;
        }
        compound.put(ASTRAL_POSITION_TAG, AstralPosition.serialize(position));
    }

    public static @Nullable AstralPosition getPlayerAstralPosition(CompoundTag compound) {
        if (!compound.contains(ASTRAL_POSITION_TAG, Tag.TAG_COMPOUND)) return null;
        CompoundTag data = compound.getCompound(ASTRAL_POSITION_TAG);
        if (data.getList(AstralPosition.COORDS_TAG, Tag.TAG_DOUBLE).size() != 3
                || !data.contains(AstralPosition.YAW_TAG, Tag.TAG_ANY_NUMERIC)
                || !data.contains(AstralPosition.PITCH_TAG, Tag.TAG_ANY_NUMERIC)) return null;
        AstralPosition position = AstralPosition.deserialize(data);
        Vec3 coords = position.coordinates();
        return Double.isFinite(coords.x) && Double.isFinite(coords.y) && Double.isFinite(coords.z)
                && Float.isFinite(position.yaw()) && Float.isFinite(position.pitch()) ? position : null;
    }

    public static void putPlayerAstralIota(CompoundTag compound, @Nullable Iota iota, ServerLevel world) {
        if (iota == null) {
            compound.remove(ASTRAL_IOTA_TAG);
            return;
        }
        compound.put(ASTRAL_IOTA_TAG, IotaType.TYPED_CODEC.encodeStart(world.registryAccess().createSerializationContext(NbtOps.INSTANCE), iota).getOrThrow());
    }

    public static @Nullable Iota getPlayerAstralIota(CompoundTag compound, ServerLevel world) {
        if (!compound.contains(ASTRAL_IOTA_TAG)) return null;
        return IotaType.TYPED_CODEC.parse(world.registryAccess().createSerializationContext(NbtOps.INSTANCE), compound.get(ASTRAL_IOTA_TAG)).result().orElse(null);
    }

    public static void putPlayerAstralOrigin(CompoundTag playerData, @Nullable Vec3 pos) {
        if (pos == null) {
            playerData.remove(ASTRAL_ORIGIN_TAG);
            return;
        }
        playerData.put(ASTRAL_ORIGIN_TAG, NbtUtils.serializeVec3d(pos));
    }

    public static @Nullable Vec3 getPlayerAstralOrigin(CompoundTag playerData) {
        if (!playerData.contains(ASTRAL_ORIGIN_TAG, Tag.TAG_LIST)) return null;
        ListTag list = playerData.getList(ASTRAL_ORIGIN_TAG, Tag.TAG_DOUBLE);
        if (list.size() != 3) return null;
        return NbtUtils.deserializeVec3d(list);
    }
}
