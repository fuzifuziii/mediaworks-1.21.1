package io.github.artynova.mediaworks.port;

import io.github.artynova.mediaworks.logic.projection.AstralPosition;
import io.github.artynova.mediaworks.util.MathUtils;
import io.github.artynova.mediaworks.util.NbtUtils;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SerializationTest {
    @Test
    void fractionalCoordinatesRoundTrip() {
        Vec3 position = new Vec3(-123.125, 64.75, 30000000.5);
        assertEquals(position, NbtUtils.deserializeVec3d(NbtUtils.serializeVec3d(position)));
    }

    @Test
    void signedHudCoordinatesRoundTrip() {
        Vec3i position = new Vec3i(-480, 270, -10);
        assertEquals(position, NbtUtils.deserializeVec3i(NbtUtils.serializeVec3i(position)));
    }

    @Test
    void astralPositionKeepsLegacyNbtShape() {
        AstralPosition original = new AstralPosition(new Vec3(-0.5, 128.25, 99), -179.5f, 89.25f);
        CompoundTag tag = AstralPosition.serialize(original);
        assertTrue(tag.contains("coords", Tag.TAG_LIST));
        assertEquals(3, tag.getList("coords", Tag.TAG_DOUBLE).size());
        assertTrue(tag.contains("yaw", Tag.TAG_FLOAT));
        assertTrue(tag.contains("pitch", Tag.TAG_FLOAT));
        assertEquals(original, AstralPosition.deserialize(tag));
    }

    @Test
    void lookDirectionMatchesMinecraftAxes() {
        assertDirection(new Vec3(0, 0, 1), MathUtils.getRotationVector(0, 0));
        assertDirection(new Vec3(-1, 0, 0), MathUtils.getRotationVector(0, 90));
        assertDirection(new Vec3(0, -1, 0), MathUtils.getRotationVector(90, 0));
    }

    @Test
    void diminishingReturnsKeepTheirOriginalFormula() {
        assertEquals(0, MathUtils.geomProgressionSum(8, 0.5, 0));
        assertEquals(8, MathUtils.geomProgressionSum(8, 0.5, 1));
        assertEquals(14, MathUtils.geomProgressionSum(8, 0.5, 3));
    }

    private static void assertDirection(Vec3 expected, Vec3 actual) {
        assertEquals(expected.x, actual.x, 0.0001);
        assertEquals(expected.y, actual.y, 0.0001);
        assertEquals(expected.z, actual.z, 0.0001);
    }
}
