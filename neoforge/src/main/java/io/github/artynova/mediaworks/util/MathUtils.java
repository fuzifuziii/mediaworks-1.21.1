package io.github.artynova.mediaworks.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.function.TriFunction;

public class MathUtils {
    public static float slowdownInterpolationProgress(float point, float leftBound, float rightBound, float growthCoeff) {
        return (float) (1 - Math.pow(growthCoeff, -((point - leftBound) / (rightBound - leftBound))));
    }

    public static TriFunction<Float, Float, Float, Float> slowdownInterpolationProgressWithCoeff(float growthCoeff) {
        return (p, l, r) -> MathUtils.slowdownInterpolationProgress(p, l, r, growthCoeff);
    }

    public static double geomProgressionSum(double first, double ratio, int num) {
        return first * (1 - Math.pow(ratio, num)) / (1 - ratio);
    }

    public static Vec3 getRotationVector(float pitch, float yaw) {
        float f = pitch * ((float) Math.PI / 180);
        float g = -yaw * ((float) Math.PI / 180);
        float h = Mth.cos(g);
        float i = Mth.sin(g);
        float j = Mth.cos(f);
        float k = Mth.sin(f);
        return new Vec3(i * j, -k, h * j);
    }
}
