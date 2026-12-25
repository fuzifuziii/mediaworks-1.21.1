package io.github.artynova.mediaworks.misc;

import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

public class LensTweaks {
    public static void init() {
        // Hex 0.12 applies ItemLens.GRID_ZOOM in HEAD as well as HAND.
        // Registering another modifier would apply the helmet zoom twice.
    }

    public static float lensHelmetGridModifier(Player player) {
        // bail if at least one other standard lens modifier is present
        if (lensInEitherHand(player)) return 1;
        return lensOnHead(player) ? 0.75f : 1;
    }

    public static boolean lensOnHead(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(HexItems.SCRYING_LENS.get());
    }

    public static boolean lensInEitherHand(Player player) {
        return player.getItemBySlot(EquipmentSlot.MAINHAND).is(HexItems.SCRYING_LENS.get()) || player.getItemBySlot(EquipmentSlot.OFFHAND).is(HexItems.SCRYING_LENS.get());
    }
}
