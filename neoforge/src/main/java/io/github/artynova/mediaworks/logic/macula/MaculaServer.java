package io.github.artynova.mediaworks.logic.macula;

import io.github.artynova.mediaworks.MediaworksAbstractions;
import io.github.artynova.mediaworks.networking.MediaworksNetworking;
import io.github.artynova.mediaworks.networking.macula.SyncMaculaContentS2CMsg;
import net.minecraft.server.level.ServerPlayer;

public class MaculaServer {

    public static Macula getMacula(ServerPlayer player) {
        return MediaworksAbstractions.getMacula(player);
    }

    public static void handleClone(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean wonGame) {
        Macula oldMacula = getMacula(oldPlayer);
        Macula newMacula = getMacula(newPlayer);
        // copy screen dimensions in any case
        newMacula.setWidth(oldMacula.getWidth());
        newMacula.setHeight(oldMacula.getHeight());
        // update the new player data with the old macula content on returning from the end, no client sync is necessary
        newMacula.clear();
        if (wonGame) newMacula.getContent().addAll(oldMacula.getContent());
        else syncContentToClient(newPlayer);
    }

    /**
     * Syncs macula data to the joining client.
     */
    public static void handleJoin(ServerPlayer player) {
        syncContentToClient(player);
    }

    public static void syncContentToClient(ServerPlayer player) {
        MediaworksNetworking.sendToPlayer(player, new SyncMaculaContentS2CMsg(getMacula(player)));
    }

    public static void syncDimensionsFromClient(ServerPlayer player, int width, int height) {
        if (width <= 0 || height <= 0 || width > 32768 || height > 32768) return;
        Macula macula = getMacula(player);
        macula.setWidth(width);
        macula.setHeight(height);
    }
}
