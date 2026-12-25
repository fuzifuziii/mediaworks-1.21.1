package io.github.artynova.mediaworks.enchantment;

import at.petrak.hexcasting.api.mod.HexConfig;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import io.github.artynova.mediaworks.api.enchantment.CloakEnchantment;
import io.github.artynova.mediaworks.item.MediaworksItems;
import io.github.artynova.mediaworks.util.HexUtils;
import io.github.artynova.mediaworks.util.MathUtils;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import io.github.artynova.mediaworks.casting.CloakCastEnvironment;

import java.util.HashMap;
import java.util.Map;

public class MediaShieldEnchantment extends CloakEnchantment {
    public static final int CUTOFF_LEVEL = 4;
    private static final Map<Integer, Float> RATIOS_CACHE = new HashMap<>();
    // Absorption increase before diminishing returns start (pre-cutoff)
    private static final float BASE_ABSORPTION_PER_LEVEL = 0.1f;    private static final float CUTOFF_LEVEL_ABSORPTION = getAbsorptionRatioForLevel(CUTOFF_LEVEL);
    private static final float POST_CUTOFF_STEP_RATIO = 0.5f;

    public static float processIncomingDamage(Player player, float amount) {
        if (amount <= 0) return amount;
        if (!(player instanceof ServerPlayer serverPlayer)) return amount;
        ItemStack stack = serverPlayer.getItemBySlot(EquipmentSlot.HEAD);
        if (!stack.is(MediaworksItems.MAGIC_CLOAK.get())) return amount;

        int level = MediaworksEnchantments.level(player, stack, MediaworksEnchantments.MEDIA_SHIELD);
        if (level <= 0) return amount;

        float maxAbsorbedAmount = amount * getAbsorptionRatioForLevel(level);
        long maxCost = (long) (maxAbsorbedAmount * HexConfig.common().mediaToHealthRate());

        long remainingCost = Math.max(0, consumeMedia(serverPlayer, stack, maxCost));

        // maxCost - remainingCost = actually consumed media, converting it back to health with the config ratio
        float absorbedAmount = (float) ((maxCost - remainingCost) / HexConfig.common().mediaToHealthRate());
        return Math.max(0, amount - absorbedAmount); // just in case
    }

    private static long consumeMedia(ServerPlayer caster, ItemStack cloakStack, long mediaCost) {
        // A shield must not consume health to prevent health damage.
        return new CloakCastEnvironment(caster, cloakStack, false).extractMedia(mediaCost, false);
    }

    /**
     * Provides the absorption ratio (e.g. 0.5 for absorbing half the damage) from cache,
     * computing if missing.
     *
     * @param level level of the enchantment.
     * @return ratio of the damage absorbed. Is mathematically capped at 0.6 as the level grows indefinitely.
     */
    public static float getAbsorptionRatioForLevel(int level) {
        return RATIOS_CACHE.computeIfAbsent(level, MediaShieldEnchantment::computeAbsorptionRatioForLevel);
    }

    /**
     * Calculates the absorption ratio (e.g. 0.5 for absorbing half the damage).
     *
     * @param level level of the enchantment.
     * @return ratio of the damage absorbed. Is mathematically capped at 0.6 as the level grows indefinitely.
     */
    private static float computeAbsorptionRatioForLevel(int level) {
        if (level <= CUTOFF_LEVEL) return level * 0.1f;
        return CUTOFF_LEVEL_ABSORPTION + (float) MathUtils.geomProgressionSum(BASE_ABSORPTION_PER_LEVEL, POST_CUTOFF_STEP_RATIO, level - CUTOFF_LEVEL);
    }

    @Override
    public int getMaxLevel() {
        return CUTOFF_LEVEL;
    }


}
