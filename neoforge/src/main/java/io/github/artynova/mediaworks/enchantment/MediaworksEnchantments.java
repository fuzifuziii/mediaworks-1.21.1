package io.github.artynova.mediaworks.enchantment;

import io.github.artynova.mediaworks.api.MediaworksAPI;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class MediaworksEnchantments {
    public static final ResourceKey<Enchantment> RECIPROCATION = key("reciprocation");
    public static final ResourceKey<Enchantment> MEDIA_SHIELD = key("media_shield");
    public static final ResourceKey<Enchantment> LOCALE_MAGNIFICATION = key("locale_magnification");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, MediaworksAPI.id(name));
    }
    public static int level(Player player, ItemStack stack, ResourceKey<Enchantment> key) {
        return player.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
    }
    public static void init() { }
    private MediaworksEnchantments() { }
}
