package io.github.artynova.mediaworks.casting.iota;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import at.petrak.hexcasting.common.lib.HexRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.HashMap;
import java.util.Map;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public class MediaworksIotaTypes {
    public static Map<ResourceLocation, IotaType<?>> TYPES = new HashMap<>();
    public static IotaType<VisageIota> VISAGE = register("visage", VisageIota.TYPE);

    public static void init() {
    }

    public static void register(RegisterEvent event) {
        event.register(HexRegistries.IOTA_TYPE, helper -> {
        for (Map.Entry<ResourceLocation, IotaType<?>> entry : TYPES.entrySet()) {
            helper.register(entry.getKey(), entry.getValue());
        }
        });
    }

    private static <U extends Iota, T extends IotaType<U>> T register(String name, T type) {
        IotaType<?> old = TYPES.put(id(name), type);
        if (old != null) {
            throw new IllegalArgumentException("Typo? Duplicate id " + name);
        }
        return type;
    }
}
