package io.github.artynova.mediaworks.api;

import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MediaworksAPI {
    public static final String MOD_ID = "mediaworks";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    /**
     * Shortcut for identifiers specific to this mod.
     */
    public static ResourceLocation id(String string) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, string);
    }
}
