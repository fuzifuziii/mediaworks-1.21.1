package io.github.artynova.mediaworks.util;

import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;

public class NbtUtils {
    public static ListTag serializeVec3d(Vec3 vec) {
        ListTag list = new ListTag();
        list.add(DoubleTag.valueOf(vec.x));
        list.add(DoubleTag.valueOf(vec.y));
        list.add(DoubleTag.valueOf(vec.z));
        return list;
    }

    public static Vec3 deserializeVec3d(ListTag list) {
        return new Vec3(list.getDouble(0), list.getDouble(1), list.getDouble(2));
    }

    public static ListTag serializeVec3i(Vec3i vec) {
        ListTag list = new ListTag();
        list.add(IntTag.valueOf(vec.getX()));
        list.add(IntTag.valueOf(vec.getY()));
        list.add(IntTag.valueOf(vec.getZ()));
        return list;
    }

    public static Vec3i deserializeVec3i(ListTag list) {
        return new Vec3i(list.getInt(0), list.getInt(1), list.getInt(2));
    }
}
