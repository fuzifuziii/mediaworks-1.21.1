package io.github.artynova.mediaworks.casting.mishap

import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import io.github.artynova.mediaworks.logic.macula.MaculaServer
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.network.chat.Component
import net.minecraft.world.item.DyeColor
import at.petrak.hexcasting.api.utils.TreeList
import io.github.artynova.mediaworks.casting.player

/**
 * A mishap triggered when an action goes against Macula rules.
 * Error message translation is expected to be at "hexcasting.mishap.black_eye.REASON", where REASON
 * is the actual string value of the string passed to the constructor. The translation is also supplied with the name
 * of the processed pattern as the first argument.
 */
class MishapBlackEye(val reason: String) : Mishap() {
    val BLINDNESS_TICKS: Int = 200

    override fun accentColor(ctx: CastingEnvironment, errorCtx: Context): FrozenPigment = dyeColor(DyeColor.BLACK)

    override fun errorMessage(ctx: CastingEnvironment, errorCtx: Context): Component =
        error("black_eye.$reason", errorCtx.name ?: Component.literal("?"))

    override fun execute(ctx: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>): TreeList<Iota> {
        ctx.player.addEffect(MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS_TICKS))
        MaculaServer.getMacula(ctx.player).clear()
        MaculaServer.syncContentToClient(ctx.player)
        return stack
    }
}
