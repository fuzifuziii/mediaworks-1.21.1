package io.github.artynova.mediaworks.logic.macula;

import io.github.artynova.mediaworks.api.logic.macula.Visage;
import io.github.artynova.mediaworks.api.logic.macula.VisageType;
import io.github.artynova.mediaworks.api.registry.MediaworksRegistries;
import io.github.artynova.mediaworks.util.NbtUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Vec3i;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VisageSerializer {
    // visage tags
    public static final String VISAGE_TYPE_TAG = "type";
    public static final String VISAGE_DATA_TAG = "data";
    // entry tags
    public static final String INSTANCE_TAG = "instance";
    public static final String ORIGIN_TAG = "origin";
    public static final String START_TIME_TAG = "start_time";
    public static final String END_TIME_TAG = "end_time";

    @Nullable
    public static VisageType<?> parseTypeFromTag(CompoundTag tag) {
        if (!tag.contains(VISAGE_TYPE_TAG, Tag.TAG_STRING)) {
            return null;
        }
        String typeKey = tag.getString(VISAGE_TYPE_TAG);
        ResourceLocation typeId = ResourceLocation.tryParse(typeKey);
        if (typeId == null) {
            return null;
        }
        return MediaworksRegistries.getVisageType(typeId);
    }

    public static <T extends Visage> CompoundTag serializeVisage(@NotNull T visage) {
        VisageType<T> type = (VisageType<T>) visage.getType();
        ResourceLocation typeId = MediaworksRegistries.getVisageTypeId(type);
        if (typeId == null) {
            throw new IllegalArgumentException("Trying to serialize a visage of an unregistered type: " + type.getClass().getTypeName());
        }
        CompoundTag compound = new CompoundTag();
        compound.put(VISAGE_TYPE_TAG, StringTag.valueOf(typeId.toString()));
        compound.put(VISAGE_DATA_TAG, type.serializeData(visage));
        return compound;
    }

    /**
     * @return Data for a {@link Visage} to be rendered, or a "garbage" if a drawable visage could not be parsed (e.g. it is invalid).
     */
    public static @NotNull Visage deserializeVisage(@NotNull CompoundTag compound) {
        VisageType<?> type = parseTypeFromTag(compound);
        if (type == null) return Visage.makeGarbageVisage(); // if stored id does not correspond to a valid type
        if (!compound.contains(VISAGE_DATA_TAG, Tag.TAG_COMPOUND)) return Visage.makeGarbageVisage();
        Visage visage = type.deserializeData(compound.getCompound(VISAGE_DATA_TAG));
        return visage == null ? Visage.makeGarbageVisage() : visage;
    }

    public static CompoundTag serializeEntry(@NotNull VisageEntry entry) {
        CompoundTag compound = new CompoundTag();
        compound.put(INSTANCE_TAG, serializeVisage(entry.getVisage()));
        Vec3i origin = entry.getOrigin();
        compound.putIntArray(ORIGIN_TAG, new int[]{origin.getX(), origin.getY(), origin.getZ()});
        compound.put(START_TIME_TAG, LongTag.valueOf(entry.getStartTime()));
        compound.put(END_TIME_TAG, LongTag.valueOf(entry.getEndTime()));
        return compound;
    }

    /**
     * @return Data for a {@link Visage} to be rendered, or null if a drawable visage could not be parsed (e.g. it is invalid or has timed out).
     */
    public static @Nullable VisageEntry deserializeEntry(@NotNull CompoundTag compound) {
        if (!compound.contains(INSTANCE_TAG, Tag.TAG_COMPOUND)
                || !compound.contains(START_TIME_TAG, Tag.TAG_ANY_NUMERIC)
                || !compound.contains(END_TIME_TAG, Tag.TAG_ANY_NUMERIC)) return null;
        // World data conversion can turn an integer list into an IntArrayTag.
        Vec3i origin;
        if (compound.contains(ORIGIN_TAG, Tag.TAG_INT_ARRAY)) {
            int[] xyz = compound.getIntArray(ORIGIN_TAG);
            if (xyz.length != 3) return null;
            origin = new Vec3i(xyz[0], xyz[1], xyz[2]);
        } else {
            var xyz = compound.getList(ORIGIN_TAG, Tag.TAG_INT);
            if (xyz.size() != 3) return null;
            origin = NbtUtils.deserializeVec3i(xyz);
        }
        Visage visage = deserializeVisage(compound.getCompound(INSTANCE_TAG));
        long startTime = compound.getLong(START_TIME_TAG);
        long endTime = compound.getLong(END_TIME_TAG);
        if (endTime < -1 || (endTime != -1 && startTime > endTime)) return null;
        return new VisageEntry(visage, origin, startTime, endTime);
    }
}
