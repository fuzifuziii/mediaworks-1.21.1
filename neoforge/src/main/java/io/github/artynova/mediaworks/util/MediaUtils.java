package io.github.artynova.mediaworks.util;

import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.utils.MediaHelper;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import io.github.artynova.mediaworks.api.logic.media.MediaDiscoveryHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class MediaUtils {
    public static List<ADMediaHolder> collectMediaHolders(List<ItemStack> stacks) {
        return stacks.stream().map(IXplatAbstractions.INSTANCE::findMediaHolder)
                .filter(Objects::nonNull).filter(ADMediaHolder::canProvide)
                .sorted((a, b) -> MediaHelper.compareMediaItem(b, a)).toList();
    }

    public static long getTotalMedia(List<ADMediaHolder> holders) {
        long total = 0;
        for (var holder : holders) {
            long media = Math.max(0, holder.withdrawMedia(-1, true));
            total = media > Long.MAX_VALUE - total ? Long.MAX_VALUE : total + media;
        }
        return total;
    }

    public static long getAvailableContextMedia(CastingEnvironment env) {
        if (env instanceof CircleCastEnv circle) return circle.getImpetus().getMedia();
        if (env instanceof at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv)
            return getTotalMedia(collectPackagedFriendlyMediaHolders(CastingVM.empty(env)));
        if (env.getCastingEntity() instanceof ServerPlayer player) return getTotalMedia(MediaHelper.scanPlayerForMediaStuff(player));
        return getTotalMedia(collectMediaHolders(env.getUsableStacks(CastingEnvironment.StackDiscoveryMode.QUERY)));
    }

    public static List<ADMediaHolder> collectPackagedFriendlyMediaHolders(CastingVM vm) {
        var data = MediaDiscoveryHandler.collectCustomPackagedHex(vm);
        var env = vm.getEnv();
        if (!(env.getCastingEntity() instanceof ServerPlayer player)) return List.of();
        ItemStack source = HexUtils.extend(env).mediaworks$getForcedCastingStack();
        if (data == null) {
            source = player.getItemInHand(env.getCastingHand());
            var hex = IXplatAbstractions.INSTANCE.findHexHolder(source);
            if (hex == null) return List.of();
            data = new io.github.artynova.mediaworks.api.logic.media.PackagedHexData(hex, IXplatAbstractions.INSTANCE.findMediaHolder(source));
        }
        var holders = new ArrayList<ADMediaHolder>();
        if (data.hexHolder().canDrawMediaFromInventory()) {
            var stacks = new ArrayList<>(player.getInventory().items);
            stacks.addAll(player.getInventory().armor);
            stacks.addAll(player.getInventory().offhand);
            stacks.addAll(at.petrak.hexcasting.api.misc.DiscoveryHandlers.collectExtraEquipments(player));
            // Capability queries may return a fresh wrapper each time. Exclude the actual stack first.
            ItemStack castingStack = source;
            stacks.removeIf(stack -> stack == castingStack);
            holders.addAll(collectMediaHolders(stacks));
        }
        if (data.mediaHolder() != null) holders.add(data.mediaHolder());
        return holders;
    }

    public static long getEntityMedia(Entity entity) {
        if (entity instanceof ItemEntity item) return getItemStackMedia(item.getItem());
        if (entity instanceof ServerPlayer player) return getPlayerMedia(player);
        return 0;
    }
    public static long getItemStackMedia(ItemStack stack) {
        var holder = IXplatAbstractions.INSTANCE.findMediaHolder(stack);
        return holder == null ? 0 : holder.withdrawMedia(-1, true);
    }
    public static long getPlayerMedia(ServerPlayer player) {
        return getAvailableContextMedia(new StaffCastEnv(player, InteractionHand.MAIN_HAND));
    }
    public static long getPosMedia(Vec3 vector, ServerLevel world) {
        var blockEntity = world.getBlockEntity(BlockPos.containing(vector));
        if (blockEntity instanceof BlockEntityAbstractImpetus impetus) return impetus.getMedia();
        if (!(blockEntity instanceof Container inventory)) return 0;
        List<ItemStack> stacks = new ArrayList<>(inventory.getContainerSize());
        for (int i = 0; i < inventory.getContainerSize(); i++) stacks.add(inventory.getItem(i));
        return getTotalMedia(collectMediaHolders(stacks));
    }
    private MediaUtils() {}
}
