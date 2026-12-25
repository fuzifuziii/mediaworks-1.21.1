package io.github.artynova.mediaworks.networking;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import io.github.artynova.mediaworks.networking.macula.SyncMaculaContentS2CMsg;
import io.github.artynova.mediaworks.networking.macula.SyncMaculaDimensionsC2SMsg;
import io.github.artynova.mediaworks.networking.projection.*;
import net.minecraft.server.level.ServerPlayer;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public class MediaworksNetworking {
    public static void init() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(SyncAstralPositionC2SMsg.TYPE, MediaworksPayload.codec(SyncAstralPositionC2SMsg::new), MediaworksPayload::apply);
        registrar.playToServer(EndProjectionC2SMsg.TYPE, MediaworksPayload.codec(EndProjectionC2SMsg::new), MediaworksPayload::apply);
        registrar.playToServer(CastAstralIotaC2SMsg.TYPE, MediaworksPayload.codec(CastAstralIotaC2SMsg::new), MediaworksPayload::apply);
        registrar.playToServer(SyncMaculaDimensionsC2SMsg.TYPE, MediaworksPayload.codec(SyncMaculaDimensionsC2SMsg::new), MediaworksPayload::apply);
        registrar.playToClient(SyncAstralPositionS2CMsg.TYPE, MediaworksPayload.codec(SyncAstralPositionS2CMsg::new), MediaworksPayload::apply);
        registrar.playToClient(EndProjectionS2CMsg.TYPE, MediaworksPayload.codec(EndProjectionS2CMsg::new), MediaworksPayload::apply);
        registrar.playToClient(SyncMaculaContentS2CMsg.TYPE, MediaworksPayload.codec(SyncMaculaContentS2CMsg::new), MediaworksPayload::apply);
        registrar.playToClient(SpawnHexParticlesS2CMsg.TYPE, SpawnHexParticlesS2CMsg.STREAM_CODEC, SpawnHexParticlesS2CMsg::apply);
    }

    public static void sendToServer(CustomPacketPayload message) {
        PacketDistributor.sendToServer(message);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload message) {
        PacketDistributor.sendToPlayer(player, message);
    }

    public static void sendToPlayers(Iterable<ServerPlayer> players, CustomPacketPayload message) {
        for (var player : players) sendToPlayer(player, message);
    }
}
