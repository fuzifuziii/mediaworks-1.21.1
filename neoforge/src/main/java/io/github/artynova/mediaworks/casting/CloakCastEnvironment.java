package io.github.artynova.mediaworks.casting;

import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import io.github.artynova.mediaworks.item.MagicCloakItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

/** Packaged casting sourced from the equipped cloak rather than a held item. */
public class CloakCastEnvironment extends PackagedItemCastEnv {
    private final ItemStack cloak;
    private final boolean overcast;

    public CloakCastEnvironment(ServerPlayer player, ItemStack cloak, boolean overcast) {
        super(player, InteractionHand.OFF_HAND);
        this.cloak = cloak;
        this.overcast = overcast;
    }
    @Override protected boolean canOvercast() { return overcast && super.canOvercast(); }
    @Override public long extractMediaEnvironment(long cost, boolean simulate) {
        if (isCreativeMode()) return 0;
        return extractMediaFromInventory(cost, canOvercast(), simulate);
    }
    @Override public FrozenPigment getPigment() {
        return ((MagicCloakItem) cloak.getItem()).getPigment(cloak);
    }
    @Override public List<ItemStack> getUsableStacks(StackDiscoveryMode mode) {
        return getUsableStacksForPlayer(mode, castingHand, caster);
    }
    @Override public List<HeldItemInfo> getPrimaryStacks() {
        return getPrimaryStacksForPlayer(castingHand, caster);
    }
}
