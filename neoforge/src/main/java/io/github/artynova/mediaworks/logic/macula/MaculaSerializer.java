package io.github.artynova.mediaworks.logic.macula;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class MaculaSerializer {
    public static final String CONTENT_TAG = "content";

    /**
     * @param compound an NbtComponent which has an {@link ListTag} entry for the macula content.
     * @param world    the player's world, for checking world age.
     */
    public static MaculaContent getContent(@NotNull CompoundTag compound, Level world) {
        return MaculaContent.deserialize(compound.getList(CONTENT_TAG, Tag.TAG_COMPOUND), world.getGameTime());
    }

    /**
     * @param compound      an NbtComponent into which the macula content {@link ListTag} will be written.
     * @param maculaContent the macula.
     * @param world         the player's world, for checking world age.
     */
    public static void putContent(@NotNull CompoundTag compound, @NotNull MaculaContent maculaContent, @NotNull Level world) {
        compound.put(CONTENT_TAG, MaculaContent.serialize(maculaContent, world.getGameTime()));
    }
}
