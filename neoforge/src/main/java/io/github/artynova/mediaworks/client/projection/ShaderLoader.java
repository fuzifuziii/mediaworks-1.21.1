package io.github.artynova.mediaworks.client.projection;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;

import static io.github.artynova.mediaworks.api.MediaworksAPI.LOGGER;
import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public class ShaderLoader implements ResourceManagerReloadListener {
    private static final ShaderLoader INSTANCE = new ShaderLoader();
    private static final ResourceLocation SHADER_ID = id("shaders/post/astral.json");
    private static PostChain shader;

    private ShaderLoader() {
    }

    private static void loadShader() {
        try {
            if (shader != null) shader.close();
            shader = new PostChain(Minecraft.getInstance().getTextureManager(), Minecraft.getInstance().getResourceManager(), Minecraft.getInstance().getMainRenderTarget(), SHADER_ID);
            setupShaderDimensions(Minecraft.getInstance().getWindow().getWidth(), Minecraft.getInstance().getWindow().getHeight());
        } catch (IOException e) {
            LOGGER.error(e);
            throw new RuntimeException(e);
        }
    }

    public static PostChain getShader() {
        if (shader == null) loadShader(); // because forge does not fire the initial reload
        return shader;
    }

    public static void setupShaderDimensions(int width, int height) {
        if (shader != null) shader.resize(width, height);
    }

    public static ShaderLoader getInstance() {
        return INSTANCE;
    }

    @Override
    public void onResourceManagerReload(ResourceManager manager) {
        loadShader();
    }
}
