package io.github.artynova.mediaworks.client.event;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.registry.ReloadListenerRegistry;
import io.github.artynova.mediaworks.client.macula.MaculaClient;
import io.github.artynova.mediaworks.client.macula.VisageRendererLoader;
import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import io.github.artynova.mediaworks.client.projection.ShaderLoader;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.server.packs.PackType;
import net.minecraft.resources.ResourceLocation;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

@OnlyIn(Dist.CLIENT)
public class MediaworksClientEvents {
    public static final ResourceLocation SHADER_RELOADER_ID = id("shader_reloader");
    public static final ResourceLocation VISAGE_RENDERER_RELOADER_ID = id("visage_renderer_reloader");

    public static void init() {
        ReloadListenerRegistry.register(PackType.CLIENT_RESOURCES, VisageRendererLoader.getInstance(), VISAGE_RENDERER_RELOADER_ID);
        ReloadListenerRegistry.register(PackType.CLIENT_RESOURCES, ShaderLoader.getInstance(), SHADER_RELOADER_ID);

        ClientTickEvent.CLIENT_POST.register(AstralProjectionClient::handlePostTick);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(AstralProjectionClient::handleQuit);

        ClientPlayerEvent.CLIENT_PLAYER_JOIN.register(MaculaClient::handleJoin);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(MaculaClient::handleQuit);
    }
}
