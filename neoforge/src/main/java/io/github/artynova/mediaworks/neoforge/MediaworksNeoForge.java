package io.github.artynova.mediaworks.neoforge;

import io.github.artynova.mediaworks.Mediaworks;
import io.github.artynova.mediaworks.MediaworksClient;
import io.github.artynova.mediaworks.api.MediaworksAPI;
import io.github.artynova.mediaworks.casting.iota.MediaworksIotaTypes;
import io.github.artynova.mediaworks.casting.pattern.MediaworksPatterns;
import io.github.artynova.mediaworks.item.MagicCloakMaterial;
import io.github.artynova.mediaworks.networking.SpawnHexParticlesS2CMsg;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(MediaworksAPI.MOD_ID)
public final class MediaworksNeoForge {
    public MediaworksNeoForge(IEventBus modBus) {
        MediaworksAttachments.TYPES.register(modBus);
        MediaworksDataComponents.TYPES.register(modBus);
        MagicCloakMaterial.MATERIALS.register(modBus);
        modBus.addListener(MediaworksPatterns::register);
        modBus.addListener(MediaworksIotaTypes::register);
        modBus.addListener(MediaworksCapabilities::register);
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            net.minecraft.core.cauldron.CauldronInteraction.WATER.map().put(
                    io.github.artynova.mediaworks.item.MediaworksItems.MAGIC_CLOAK.get(),
                    net.minecraft.core.cauldron.CauldronInteraction.DYED_ITEM);
        }));
        modBus.addListener(io.github.artynova.mediaworks.networking.MediaworksNetworking::register);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(MediaworksClient::init));
        }
        Mediaworks.init();
    }
}
