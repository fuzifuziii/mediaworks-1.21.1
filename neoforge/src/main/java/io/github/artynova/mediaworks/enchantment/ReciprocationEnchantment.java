package io.github.artynova.mediaworks.enchantment;

import at.petrak.hexcasting.api.addldata.ADHexHolder;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import io.github.artynova.mediaworks.api.enchantment.CloakEnchantment;
import io.github.artynova.mediaworks.casting.DamageSourceReciprocationOvercast;
import io.github.artynova.mediaworks.casting.ExtendedCastingContext;
import io.github.artynova.mediaworks.item.MediaworksItems;
import io.github.artynova.mediaworks.util.HexUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import io.github.artynova.mediaworks.casting.CloakCastEnvironment;

import java.util.List;

public class ReciprocationEnchantment extends CloakEnchantment {
    /**
     * Used to avoid stack overflow in case reciprocation loops due to casting from health,
     * but cannot kill the player for some reason.
     */
    public static final int MAX_RECIPROCATION_REPS = 50;


    public static void processPlayerHurt(DamageSource source, Player maybeUser) {
        if (!(maybeUser instanceof ServerPlayer player)) return;

        ItemStack stack = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!stack.is(MediaworksItems.MAGIC_CLOAK.get())) return;

        int level = MediaworksEnchantments.level(player, stack, MediaworksEnchantments.RECIPROCATION);
        if (level <= 0) return;

        ADHexHolder holder = IXplatAbstractions.INSTANCE.findHexHolder(stack);
        assert holder != null;
        List<Iota> hex = holder.getHex(player.serverLevel());
        if (hex == null) return;

        CastingEnvironment context = new CloakCastEnvironment(player, stack, true);
        ExtendedCastingContext extended = HexUtils.extend(context);
        extended.mediaworks$setForcedCastingStack(stack);
        // carry over previous reciprocation reps
        if (source instanceof DamageSourceReciprocationOvercast reciprocationOvercast) {
            int reps = reciprocationOvercast.getReps();
            if (reps >= MAX_RECIPROCATION_REPS) return; // terminate if we seem to be looping endlessly
            extended.mediaworks$setReciprocationReps(reps);
        }

        try {
            CastingVM.empty(context).queueExecuteAndWrapIotas(hex, player.serverLevel());
        } finally {
            extended.mediaworks$setForcedCastingStack(null);
        }
    }

    public int getMinPower(int level) {
        return 1;
    }

    public int getMaxPower(int level) {
        return this.getMinPower(level) + 40;
    }
}
