package io.github.artynova.mediaworks.logic.macula;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * Macula-specialized Array List extension, for clearer code and as a container for
 * helper methods.
 */
public class MaculaContent extends ArrayList<VisageEntry> {
    public static final Comparator<VisageEntry> DEPTH_COMPARATOR = Comparator.comparingInt(entry -> entry.getOrigin().getZ());

    public static ListTag serialize(@NotNull MaculaContent maculaContent, long currentTime) {
        ListTag list = new ListTag();
        for (VisageEntry entry : maculaContent) {
            if (entry.hasTimedOut(currentTime)) continue;
            if (list.size() >= Macula.MAX_VISAGES) break;
            list.add(VisageSerializer.serializeEntry(entry));
        }
        return list;
    }

    /**
     * Deserializes a trimmed version of the macula (
     */
    public static MaculaContent deserialize(@NotNull ListTag list, long currentTime) {
        MaculaContent maculaContent = new MaculaContent();

        if (list.isEmpty()) return maculaContent;
        if (list.getElementType() != Tag.TAG_COMPOUND) return maculaContent;
        for (Tag element : list) {
            VisageEntry entry = VisageSerializer.deserializeEntry((CompoundTag) element);
            if (entry == null || entry.hasTimedOut(currentTime)) continue;
            maculaContent.add(entry);
            if (maculaContent.size() >= Macula.MAX_VISAGES) break;
        }
        return maculaContent;
    }

    /**
     * Run a standard stable sort that arranges the entries in display order.
     */
    public void sortByDepth() {
        sort(DEPTH_COMPARATOR);
    }
}
