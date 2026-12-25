package io.github.artynova.mediaworks;

import io.github.artynova.mediaworks.item.MagicCloakItem;
import io.github.artynova.mediaworks.logic.macula.Macula;
import io.github.artynova.mediaworks.logic.projection.AstralProjection;
import io.github.artynova.mediaworks.neoforge.MediaworksAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ArmorItem;
import org.jetbrains.annotations.NotNull;

public final class MediaworksAbstractions {
    public static @NotNull AstralProjection getProjection(@NotNull ServerPlayer player) {
        return player.getData(MediaworksAttachments.PROJECTION);
    }
    public static @NotNull Macula getMacula(@NotNull ServerPlayer player) {
        return player.getData(MediaworksAttachments.MACULA);
    }
    public static ArmorItem makeMagicCloakItem() { return new MagicCloakItem(); }
    public static void initLoaderSpecificInterop() {
        // Curios capability registration is performed on RegisterCapabilitiesEvent.
    }
    private MediaworksAbstractions() {}
}
