package io.github.artynova.mediaworks.client.util;

import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.common.particles.ConjureParticleOptions;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.artynova.mediaworks.mixin.projection.WorldRendererAccessor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.function.TriFunction;

import java.util.Random;

@OnlyIn(Dist.CLIENT)
public class RenderUtils {
    private static final Random RANDOM = new Random();

    public static void renderPlayerEntity(Player player, PoseStack matrixStack, LevelRenderer worldRenderer, Camera camera, float tickDelta, MultiBufferSource consumers) {
        matrixStack.pushPose();
        try {
            ((WorldRendererAccessor) worldRenderer).callRenderEntity(player, camera.getPosition().x, camera.getPosition().y, camera.getPosition().z, tickDelta, matrixStack, consumers);
        } finally {
            matrixStack.popPose();
        }
    }

    public static void drawRect(PoseStack matrixStack, float x, float y, float width, float height, int color) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();

        RenderSystem.defaultBlendFunc();
        Matrix4f matrix = matrixStack.last().pose();
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        builder.addVertex(matrix, x, y, 0f).setColor(color);
        builder.addVertex(matrix, x, y + height, 0f).setColor(color);
        builder.addVertex(matrix, x + width, y + height, 0f).setColor(color);
        builder.addVertex(matrix, x + width, y, 0f).setColor(color);
        BufferUploader.drawWithShader(builder.buildOrThrow());
        RenderSystem.disableBlend();
    }

    /**
     * @param point         number that represents proximity of the color to rightColor, between 0 and rightBound.
     * @param leftBound     least acceptable value for point.
     * @param rightBound    max acceptable value for point.
     * @param leftColor     color when point is 0.
     * @param rightColor    color when point is rightBound.
     * @param deltaFunction function that returns custom interpolation delta between 0 and 1 based on point, left, and right bounds.
     * @return color with its RGBA components linearly interpolated between leftColor's and rightColor's
     */
    public static int interpolateColor(float point, float leftBound, float rightBound, int leftColor, int rightColor, TriFunction<Float, Float, Float, Float> deltaFunction) {
        point = Math.min(Math.max(point, leftBound), rightBound);
        float progress = deltaFunction.apply(point, leftBound, rightBound);

        int alpha = (int) (Mth.lerp(progress, (leftColor >> 24) & 0xFF, (rightColor >> 24) & 0xFF));
        int red = (int) (Mth.lerp(progress, (leftColor >> 16) & 0xFF, (rightColor >> 16) & 0xFF));
        int green = (int) (Mth.lerp(progress, (leftColor >> 8) & 0xFF, (rightColor >> 8) & 0xFF));
        int blue = (int) (Mth.lerp(progress, leftColor & 0xFF, rightColor & 0xFF));

        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    // The following code is verbatim from Hex Casting, used to reproduce their casting particles with more control
    public static void renderHexParticleSpray(ParticleSpray spray, FrozenPigment colorizer) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        for (int i = 0; i < spray.getCount(); i++) {
            // For the colors, pick any random time to get a mix of colors
            var color = colorizer.getColorProvider().getColor(RANDOM.nextFloat() * 256f, Vec3.ZERO);

            var offset = randomInCircle(Math.PI * 2).normalize()
                    .scale(RANDOM.nextFloat() * spray.getFuzziness() / 2);
            var pos = spray.getPos().add(offset);

            var phi = Math.acos(1.0 - RANDOM.nextDouble() * (1.0 - Math.cos(spray.getSpread())));
            var theta = Math.PI * 2.0 * RANDOM.nextDouble();
            var v = spray.getVel().normalize();
            // pick any old vector to get a vector normal to v with
            Vec3 k;
            if (v.x == 0.0 && v.y == 0.0) {
                // oops, pick a *different* normal
                k = new Vec3(1.0, 0.0, 0.0);
            } else {
                k = v.cross(new Vec3(0.0, 0.0, 1.0));
            }
            var velUnlen = v.scale(Math.cos(phi))
                    .add(k.scale(Math.sin(phi) * Math.cos(theta)))
                    .add(v.cross(k).scale(Math.sin(phi) * Math.sin(theta)));
            var vel = velUnlen.scale(spray.getVel().length() / 20);

            level.addParticle(
                    new ConjureParticleOptions(color),
                    pos.x, pos.y, pos.z,
                    vel.x, vel.y, vel.z
            );
        }
    }

    private static Vec3 randomInCircle(double maxTh) {
        var th = RANDOM.nextDouble(0.0, maxTh + 0.001);
        var z = RANDOM.nextDouble(-1.0, 1.0);
        return new Vec3(Math.sqrt(1.0 - z * z) * Math.cos(th), Math.sqrt(1.0 - z * z) * Math.sin(th), z);
    }
}
