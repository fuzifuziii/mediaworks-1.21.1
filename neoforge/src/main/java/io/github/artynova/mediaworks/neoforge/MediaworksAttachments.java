package io.github.artynova.mediaworks.neoforge;

import io.github.artynova.mediaworks.api.MediaworksAPI;
import io.github.artynova.mediaworks.api.logic.PersistentDataContainer;
import io.github.artynova.mediaworks.logic.macula.Macula;
import io.github.artynova.mediaworks.logic.projection.AstralProjection;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Function;
import java.util.function.Supplier;

/** Server-player state follows the entity lifecycle; no global player maps. */
public final class MediaworksAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MediaworksAPI.MOD_ID);
    public static final Supplier<AttachmentType<AstralProjection>> PROJECTION = TYPES.register(
            "projection_holder", () -> persistent(AstralProjection::new));
    public static final Supplier<AttachmentType<Macula>> MACULA = TYPES.register(
            "macula_holder", () -> persistent(Macula::new));

    private static <T extends PersistentDataContainer> AttachmentType<T> persistent(Function<ServerPlayer, T> factory) {
        Function<IAttachmentHolder, T> create = holder -> {
            if (!(holder instanceof ServerPlayer player))
                throw new IllegalArgumentException("Mediaworks player state requires a server player");
            return factory.apply(player);
        };
        return AttachmentType.builder(create).serialize(new IAttachmentSerializer<CompoundTag, T>() {
            @Override public T read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider registries) {
                T state = create.apply(holder);
                state.readFromNbt(tag);
                return state;
            }
            @Override public CompoundTag write(T state, HolderLookup.Provider registries) {
                CompoundTag tag = new CompoundTag();
                state.writeToNbt(tag);
                return tag;
            }
        }).build();
    }

    private MediaworksAttachments() {}
}
