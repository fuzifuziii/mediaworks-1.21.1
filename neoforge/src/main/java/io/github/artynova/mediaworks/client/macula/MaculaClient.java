package io.github.artynova.mediaworks.client.macula;

import io.github.artynova.mediaworks.api.client.macula.VisageRenderer;
import io.github.artynova.mediaworks.logic.macula.MaculaContent;
import io.github.artynova.mediaworks.logic.macula.MaculaSerializer;
import io.github.artynova.mediaworks.networking.MediaworksNetworking;
import io.github.artynova.mediaworks.networking.macula.SyncMaculaDimensionsC2SMsg;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class MaculaClient {
    private static final Minecraft CLIENT = Minecraft.getInstance();
    private static List<VisageRenderer.Prepared> preparedRenderers = new ArrayList<>();

    public static void render(PoseStack matrixStack, float tickDelta) {
        if (CLIENT.level == null) return;
        preparedRenderers.forEach(renderer -> renderer.render(matrixStack, tickDelta));
        preparedRenderers.removeIf(VisageRenderer.Prepared::doneDisplaying);
    }

    public static void tick() {
        preparedRenderers.forEach(VisageRenderer.Prepared::tick);
    }

    public static void syncFromServer(CompoundTag maculaCompound) {
        if (CLIENT.level == null) return;
        MaculaContent maculaContent = MaculaSerializer.getContent(maculaCompound, CLIENT.level);
        setVisages(maculaContent);
    }

    /**
     * Converts the Macula content into an efficient rendering-ready list and stores the list.
     */
    public static void setVisages(MaculaContent maculaContent) {
        maculaContent.sortByDepth();
        List<VisageRenderer.Prepared> newList = new ArrayList<>();
        maculaContent.forEach(entry -> newList.add(VisageRendererLoader.getRenderer(entry.getVisage()).prepare(entry)));
        preparedRenderers = newList;
    }

    public static void sendDimensions() {
        MediaworksNetworking.sendToServer(new SyncMaculaDimensionsC2SMsg(CLIENT.getWindow().getGuiScaledWidth(), CLIENT.getWindow().getGuiScaledHeight()));
    }

    /**
     * Sends initial macula dimensions.
     */
    public static void handleJoin(Player player) {
        sendDimensions();
    }

    /**
     * Clears the rendering list.
     */
    public static void handleQuit(Player player) {
        preparedRenderers = new ArrayList<>();
    }
}
