package io.github.artynova.mediaworks.client.projection;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.artynova.mediaworks.client.projection.camera.AstralCameraEntity;
import io.github.artynova.mediaworks.client.util.RenderUtils;
import io.github.artynova.mediaworks.logic.projection.AstralPosition;
import io.github.artynova.mediaworks.networking.MediaworksNetworking;
import io.github.artynova.mediaworks.networking.projection.CastAstralIotaC2SMsg;
import io.github.artynova.mediaworks.networking.projection.EndProjectionC2SMsg;
import io.github.artynova.mediaworks.networking.projection.SyncAstralPositionC2SMsg;
import io.github.artynova.mediaworks.util.HexUtils;
import io.github.artynova.mediaworks.util.MathUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.FogRenderer;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.function.TriFunction;

@OnlyIn(Dist.CLIENT)
public class AstralProjectionClient {
    private static final Minecraft CLIENT = Minecraft.getInstance();
    private static final TriFunction<Float, Float, Float, Float> INTERPOLATION_DELTA_FUNCTION = MathUtils.slowdownInterpolationProgressWithCoeff(10);
    private static final int CLOSE_OVERLAY_COLOR = 0x00_888888;
    private static final int FAR_OVERLAY_COLOR = 0xEE_111111;
    private static final float[] FOG_COMPONENTS = new float[]{0.588f, 0.588f, 0.588f};
    private static final float FOG_THICKENING_GRADIENT_BLOCKS = 1.0f;
    private static final float FAR_FOG_RADIUS = 16f;
    private static AstralCameraEntity astralCamera;
    private static AstralAmbienceLoop ambienceLoop;

    /**
     * Ticks the astral camera.
     */
    public static void handlePostTick(Minecraft client) {
        if (client.isPaused()) return;
        if (!isDissociated()) return;

        double prevX = astralCamera.getX();
        double prevY = astralCamera.getY();
        double prevZ = astralCamera.getZ();

        astralCamera.tick();

        astralCamera.xo = prevX;
        astralCamera.yo = prevY;
        astralCamera.zo = prevZ;

        syncToServer();
    }

    /**
     * Removes the stored astral camera and shader.
     */
    public static void handleQuit(LocalPlayer player) {
        if (!isDissociated()) return;
        astralCamera = null;
        CLIENT.getSoundManager().stop(ambienceLoop);
        ambienceLoop = null;
    }

    /** Renders the stationary player body and the astral self in detached view. */
    public static void renderAstralBody(PoseStack matrixStack, LevelRenderer worldRenderer, Camera camera, float tickDelta, MultiBufferSource consumers) {
        RenderUtils.renderPlayerEntity(CLIENT.player, matrixStack, worldRenderer, camera, tickDelta, consumers);
        if (camera.isDetached()) {
            RenderUtils.renderPlayerEntity(astralCamera, matrixStack, worldRenderer, camera, tickDelta, consumers);
        }
    }

    public static void applyFogPosition(float viewDistance, FogRenderer.FogMode fogType) {
        float fogRadius = Math.min(viewDistance, (float) HexUtils.getAmbitRadius(Minecraft.getInstance().player));
        LocalPlayer player = CLIENT.player;
        double ambit = HexUtils.getAmbitRadius(player);
        float squaredDist = (float) astralCamera.position().distanceToSqr(player.position());
        float squaredAmbit = (float) (ambit * ambit);
        if (squaredDist > squaredAmbit) {
            float squaredFullFogDist = Mth.square((float) ambit + FOG_THICKENING_GRADIENT_BLOCKS);
            float squaredDistClamped = Mth.clamp(squaredDist, squaredAmbit, squaredFullFogDist);
            // if the player has passed the natural ambit, rapidly approach fog radius towards FOG_RADIUS_BEYOND_AMBIT depending on how close to the ambit limit the player is
            fogRadius = Mth.lerp(INTERPOLATION_DELTA_FUNCTION.apply(squaredDistClamped, squaredAmbit, squaredFullFogDist), fogRadius, FAR_FOG_RADIUS);
        }
        float fogStart, fogEnd;
        if (fogType == FogRenderer.FogMode.FOG_SKY) {
            fogStart = 0.0F;
            fogEnd = fogRadius * 0.8F;
        } else {
            fogStart = fogRadius * 0.25F;
            fogEnd = fogRadius;
        }
        RenderSystem.setShaderFogStart(fogStart);
        RenderSystem.setShaderFogEnd(fogEnd);
        RenderSystem.setShaderFogShape(FogShape.SPHERE);
    }

    public static void applyBaseColor() {
        RenderSystem.clearColor(FOG_COMPONENTS[0], FOG_COMPONENTS[1], FOG_COMPONENTS[2], 0.0f);
    }

    public static void applyFogColor() {
        RenderSystem.setShaderFogColor(FOG_COMPONENTS[0], FOG_COMPONENTS[1], FOG_COMPONENTS[2]);
    }

    public static void renderShader(float tickDelta) {
        ShaderLoader.getShader().process(tickDelta);
        CLIENT.getMainRenderTarget().bindWrite(false);
    }

    public static void renderOverlay(PoseStack matrixStack) {
        int scaledWidth = CLIENT.getWindow().getGuiScaledWidth();
        int scaledHeight = CLIENT.getWindow().getGuiScaledHeight();
        Minecraft client = Minecraft.getInstance();
        float squaredDistance = (float) astralCamera.position().distanceToSqr(client.player.position());
        int color = RenderUtils.interpolateColor(squaredDistance, 0, (float) Math.pow(HexUtils.getAmbitRadius(client.player), 2), CLOSE_OVERLAY_COLOR, FAR_OVERLAY_COLOR, INTERPOLATION_DELTA_FUNCTION);
        RenderUtils.drawRect(matrixStack, 0, 0, scaledWidth, scaledHeight, color);
    }

    public static void startProjection() {
        LocalPlayer player = CLIENT.player;
        ambienceLoop = new AstralAmbienceLoop(player);
        astralCamera = new AstralCameraEntity(CLIENT, CLIENT.level);
        astralCamera.input = new KeyboardInput(CLIENT.options);
        CLIENT.getSoundManager().play(ambienceLoop);
        clearInputActivities(player.input);
        player.input = new Input();
        CLIENT.setCameraEntity(astralCamera);
        MutableComponent text = Component.translatable("mediaworks.message.projection", CLIENT.options.keyInventory.getTranslatedKeyMessage());
        CLIENT.gui.setOverlayMessage(text, false);
        CLIENT.getNarrator().sayNow(text);
    }

    private static void clearInputActivities(Input input) {
        input.jumping = false;
        input.shiftKeyDown = false;
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
    }

    public static void tryCast() {
        MediaworksNetworking.sendToServer(new CastAstralIotaC2SMsg());
    }

    public static void endProjection() {
        if (!isDissociated()) return;
        CLIENT.setCameraEntity(CLIENT.player);
        CLIENT.player.input = new KeyboardInput(CLIENT.options);
        astralCamera = null;
        CLIENT.getSoundManager().stop(ambienceLoop);
        ambienceLoop = null;
    }

    public static boolean isDissociated() {
        return astralCamera != null;
    }

    /**
     * Should not be called on a non-dissociated client.
     *
     * @return coordinates of the astral camera.
     */
    private static AstralPosition getAstralPosition() {
        assert isDissociated(); // should NOT be called on a non-dissociated client
        return new AstralPosition(astralCamera.position(), astralCamera.getYRot(), astralCamera.getXRot());
    }

    public static void syncToServer() {
        if (!isDissociated()) return;
        MediaworksNetworking.sendToServer(new SyncAstralPositionC2SMsg(getAstralPosition()));
    }

    public static void syncFromServer(AstralPosition incoming) {
        if (!isDissociated()) startProjection();
        astralCamera.moveTo(incoming.coordinates().x, incoming.coordinates().y, incoming.coordinates().z, incoming.yaw(), incoming.pitch());
    }

    public static void initiateEarlyEnd() {
        MediaworksNetworking.sendToServer(new EndProjectionC2SMsg());
    }

    public static AstralCameraEntity getAstralCamera() {
        return astralCamera;
    }
}
