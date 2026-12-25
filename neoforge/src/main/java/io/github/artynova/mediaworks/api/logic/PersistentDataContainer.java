package io.github.artynova.mediaworks.api.logic;

import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;

/**
 * Interface implemented by objects which are used as bases for platform-specific persistent data implementations.
 */
public interface PersistentDataContainer {
    void readFromNbt(@NotNull CompoundTag tag);

    void writeToNbt(@NotNull CompoundTag tag);
}
