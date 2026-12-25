package io.github.artynova.mediaworks.logic.projection;

import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.ExecutionClientView;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import net.minecraft.core.Holder;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import dev.architectury.event.EventResult;
import io.github.artynova.mediaworks.MediaworksAbstractions;
import io.github.artynova.mediaworks.effect.MediaworksEffects;
import io.github.artynova.mediaworks.networking.MediaworksNetworking;
import io.github.artynova.mediaworks.networking.SpawnHexParticlesS2CMsg;
import io.github.artynova.mediaworks.networking.projection.EndProjectionS2CMsg;
import io.github.artynova.mediaworks.networking.projection.SyncAstralPositionS2CMsg;
import io.github.artynova.mediaworks.sound.MediaworksSounds;
import io.github.artynova.mediaworks.util.HexUtils;
import io.github.artynova.mediaworks.util.PlayerHelpers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;

public class AstralProjectionServer {
    public static final int NAUSEA_TICKS = 200;
    public static final int NAUSEA_AMPLIFIER = 4;
    public static final double INITIAL_HEIGHT_OFFSET = 0.5;
    public static final int PARTICLE_COUNT_PER_TICK = 3;
    public static final int CAST_COOLDOWN_TICKS = 10;
    public static final double SQUARED_BODY_MOVEMENT_LIMIT = 9.0;


    public static AstralProjection getProjection(ServerPlayer player) {
        return MediaworksAbstractions.getProjection(player);
    }

    public static boolean isProjecting(ServerPlayer player) {
        return getProjection(player).isActive();
    }

    public static void syncFromClient(ServerPlayer player, AstralPosition position) {
        if (!isProjecting(player) || !player.isAlive()
                || !player.hasEffect(MediaworksEffects.projection())) return;
        Vec3 coordinates = position.coordinates();
        if (!Double.isFinite(coordinates.x) || !Double.isFinite(coordinates.y) || !Double.isFinite(coordinates.z)
                || !Float.isFinite(position.yaw()) || !Float.isFinite(position.pitch())) return;

        // check if the camera has left the ambit
        if (!HexUtils.isInAmbit(position.coordinates(), player)) {
            endProjectionAbruptly(player);
            return;
        }
        getProjection(player).setPosition(position);

        // spawn particles for everybody nearby, except the dissociated player
        Vec3 eyePos = position.coordinates().add(0, player.getEyeHeight(), 0);
        ParticleSpray spray = ParticleSpray.cloud(eyePos, 1.0, PARTICLE_COUNT_PER_TICK);
        FrozenPigment color = IXplatAbstractions.INSTANCE.getPigment(player);
        List<ServerPlayer> players = PlayerHelpers.playersNear(spray.getPos(), 128.0, player.serverLevel(), otherPlayer -> otherPlayer != player);
        var message = new SpawnHexParticlesS2CMsg(spray, color);
        for (var recipient : players) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(recipient, message);
        }
    }

    public static void syncToClient(ServerPlayer player, AstralPosition position) {
        MediaworksNetworking.sendToPlayer(player, new SyncAstralPositionS2CMsg(position));
    }

    /**
     * Starts the projection state. Does not consider the buff.
     */
    public static void startProjection(ServerPlayer player) {
        if (!isProjecting(player)) {
            AstralProjection projection = getProjection(player);
            projection.setOrigin(player.position());
            AstralPosition position = new AstralPosition(new Vec3(player.getX(), player.getY() + INITIAL_HEIGHT_OFFSET, player.getZ()), player.getYHeadRot(), player.getXRot());
            projection.setPosition(position);
            syncToClient(player, position);
        }
    }

    /**
     * Ends the projection state. Does not consider the buff.
     */
    public static void endProjection(ServerPlayer player) {
        MediaworksNetworking.sendToPlayer(player, new EndProjectionS2CMsg());
        getProjection(player).end();
        player.playNotifySound(MediaworksSounds.PROJECTION_RETURN.get(), SoundSource.PLAYERS, 1f, 1f);
    }

    /**
     * Removes the projection buff.
     * If the buff was present, this triggers removal of client-side projection as a normal response to buff removal.
     */
    public static void endProjectionEarly(ServerPlayer player) {
        player.removeEffect(MediaworksEffects.projection());
    }

    /**
     * Ends projection early and applies a nausea effect.
     */
    public static void endProjectionAbruptly(ServerPlayer player) {
        endProjectionEarly(player);
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, NAUSEA_TICKS, NAUSEA_AMPLIFIER));
    }

    /**
     * Evaluates the astral iota captured from ravenmind, if any.
     */
    public static void evaluateIota(ServerPlayer player) {
        AstralProjection projection = getProjection(player);
        if (!projection.isActive() || !player.hasEffect(MediaworksEffects.projection())
                || !player.isAlive() || projection.getCooldown() > 0) return;
        projection.setCooldown(CAST_COOLDOWN_TICKS);
        CastingVM harness = CastingVM.empty(new StaffCastEnv(player, InteractionHand.MAIN_HAND));
        Iota iota = projection.getIota();
        if (iota == null) return; // missing astral iota = non-op
        ExecutionClientView outcome;
        if (iota instanceof ListIota listIota) {
            outcome = harness.queueExecuteAndWrapIotas(HexUtils.decompose(listIota), player.serverLevel());
        } else {
            outcome = harness.queueExecuteAndWrapIota(iota, player.serverLevel());
        }
        // terminate after encountering an issue
        if (!outcome.component2().getSuccess()) endProjectionAbruptly(player);
    }

    public static void handlePlayerTick(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        AstralProjection projection = getProjection(serverPlayer);
        if (!projection.isActive()) return;

        // Check the final effect state after removal/expiry, including removals
        // cancelled by other mods. MobEffect no longer has an onRemoved hook.
        if (!player.hasEffect(MediaworksEffects.projection())) {
            endProjection(serverPlayer);
            return;
        }

        // check if the body has moved from casting point too much
        if (projection.getOrigin() == null || player.position().distanceToSqr(projection.getOrigin()) > SQUARED_BODY_MOVEMENT_LIMIT) {
            endProjectionAbruptly(serverPlayer);
        }
        projection.tickCooldown();
    }

    /**
     * If the player has stored astral projection information (was projecting when quit),
     * makes the client start projection with camera synchronized to its recorded data.
     */
    public static void handleJoin(ServerPlayer player) {
        AstralProjection projection = getProjection(player);
        if (projection.getPosition() != null && player.hasEffect(MediaworksEffects.projection())) {
            syncToClient(player, projection.getPosition());
        } else {
            projection.end();
        }
    }

    /**
     * Clears projection of the old player if cloning happens due to leaving the end.
     * Needed because this does not get picked up by the dimension change event.
     */
    public static void handleClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean wonGame) {
        if (!isProjecting(oldPlayer) && !isProjecting(newPlayer)) return;
        getProjection(oldPlayer).end();
        if (wonGame) endProjectionAbruptly(newPlayer);
        endProjection(newPlayer);
    }


    public static EventResult handleDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof ServerPlayer serverPlayer)) return EventResult.pass();
        if (!isProjecting(serverPlayer)) return EventResult.pass();
        endProjectionEarly(serverPlayer);
        return EventResult.pass();
    }

    /**
     * Ends the Astral Projection state if the player body manages to change dimensions.
     */
    public static void handleDimensionChange(ServerPlayer player, ResourceKey<Level> previous, ResourceKey<Level> current) {
        if (!isProjecting(player)) return;
        endProjectionAbruptly(player);
    }
}
