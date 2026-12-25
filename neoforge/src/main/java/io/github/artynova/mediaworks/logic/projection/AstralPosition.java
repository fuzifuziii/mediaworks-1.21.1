package io.github.artynova.mediaworks.logic.projection;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record AstralPosition(Vec3 coordinates, float yaw, float pitch) {
    public static final String COORDS_TAG = "coords";
    public static final String YAW_TAG = "yaw";
    public static final String PITCH_TAG = "pitch";

    public static CompoundTag serialize(AstralPosition data) {
        CompoundTag compound = new CompoundTag();
        ListTag coords = new ListTag();
        coords.add(DoubleTag.valueOf(data.coordinates().x));
        coords.add(DoubleTag.valueOf(data.coordinates().y));
        coords.add(DoubleTag.valueOf(data.coordinates().z));
        compound.put(COORDS_TAG, coords);
        compound.putFloat(YAW_TAG, data.yaw);
        compound.putFloat(PITCH_TAG, data.pitch);
        return compound;
    }

    public static AstralPosition deserialize(@NotNull CompoundTag compound) {
        ListTag coordsList = compound.getList(COORDS_TAG, Tag.TAG_DOUBLE);
        Vec3 coords = new Vec3(coordsList.getDouble(0), coordsList.getDouble(1), coordsList.getDouble(2));
        float yaw = compound.getFloat(YAW_TAG);
        float pitch = compound.getFloat(PITCH_TAG);
        return new AstralPosition(coords, yaw, pitch);
    }
}
