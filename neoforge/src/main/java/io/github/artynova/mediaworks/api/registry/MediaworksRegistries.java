package io.github.artynova.mediaworks.api.registry;

import dev.architectury.registry.registries.Registrar;
import dev.architectury.registry.registries.RegistrarManager;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import io.github.artynova.mediaworks.api.logic.macula.VisageType;
import net.minecraft.resources.ResourceLocation;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public class MediaworksRegistries {
    public static final Registrar<VisageType<?>> VISAGE_TYPES = RegistrarManager.get(MediaworksAPI.MOD_ID).builder(id("visage_type"), new VisageType<?>[]{}).syncToClients().build();

    // empty, but called to load the class and run static initialization code
    public static void init() {
    }


    public static VisageType<?> getVisageType(ResourceLocation id) {
        return VISAGE_TYPES.get(id);
    }

    public static ResourceLocation getVisageTypeId(VisageType<?> type) {
        return VISAGE_TYPES.getId(type);
    }
}
