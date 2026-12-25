package io.github.artynova.mediaworks.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Predicate;

public class PlayerHelpers {
    public static List<ServerPlayer> playersNear(Vec3 pos, double radius, ServerLevel serverWorld, Predicate<ServerPlayer> extraTest) {
        double radiusSquared = radius * radius;
        return serverWorld.getPlayers(player -> player.distanceToSqr(pos) <= radiusSquared && extraTest.test(player));
    }

    public static List<ServerPlayer> playersNear(Vec3 pos, double radius, ServerLevel serverWorld) {
        return playersNear(pos, radius, serverWorld, player -> true);
    }
}
