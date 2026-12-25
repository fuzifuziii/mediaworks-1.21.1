package io.github.artynova.mediaworks.casting.pattern.spell.great

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getPositiveDouble
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapImmuneEntity
import at.petrak.hexcasting.api.misc.MediaConstants
import io.github.artynova.mediaworks.api.casting.RavenmindSpellAction
import io.github.artynova.mediaworks.casting.player
import io.github.artynova.mediaworks.effect.MediaworksEffects
import io.github.artynova.mediaworks.logic.projection.AstralProjectionServer
import net.minecraft.world.effect.MobEffectInstance

class OpAstralProjection : RavenmindSpellAction {
    override val argc = 1
    private val costPerSecond = MediaConstants.DUST_UNIT * 2

    override fun execute(args: List<Iota>, ctx: CastingEnvironment, ravenmind: Iota?): SpellAction.Result {
        val duration = args.getPositiveDouble(0, argc)
        val player = ctx.player
        if (player.hasEffect(MediaworksEffects.projection())) throw MishapImmuneEntity(player)
        return SpellAction.Result(
            Spell(duration, ravenmind), (duration * costPerSecond).toLong(),
            listOf(ParticleSpray.burst(player.position(), 1.0))
        )
    }

    private data class Spell(val duration: Double, val ravenmind: Iota?) : RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            if (ctx.player.addEffect(MobEffectInstance(
                MediaworksEffects.projection(), (duration * 20).toInt().coerceAtLeast(1), 0, false, false
            ))) AstralProjectionServer.getProjection(ctx.player).iota = ravenmind
        }
    }
}
