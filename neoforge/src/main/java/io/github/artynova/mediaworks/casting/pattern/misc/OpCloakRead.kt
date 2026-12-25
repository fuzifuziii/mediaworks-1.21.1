package io.github.artynova.mediaworks.casting.pattern.misc

import at.petrak.hexcasting.api.addldata.ADIotaHolder
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.xplat.IXplatAbstractions
import io.github.artynova.mediaworks.item.MediaworksItems
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import io.github.artynova.mediaworks.casting.player

class OpCloakRead : ConstMediaAction {
    override val argc: Int = 0
    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val stack: ItemStack = ctx.player.getItemBySlot(EquipmentSlot.HEAD)
        if (!stack.`is`(MediaworksItems.MAGIC_CLOAK.get())) return listOf(NullIota())
        val holder: ADIotaHolder = IXplatAbstractions.INSTANCE.findDataHolder(stack)!!
        return listOf(holder.readIota() ?: NullIota())
    }
}
