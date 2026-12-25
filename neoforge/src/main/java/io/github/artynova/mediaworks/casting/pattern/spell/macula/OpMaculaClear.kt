package io.github.artynova.mediaworks.casting.pattern.spell.macula

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import io.github.artynova.mediaworks.logic.macula.MaculaServer
import io.github.artynova.mediaworks.casting.player

class OpMaculaClear : SpellAction {
    override val argc: Int = 0
    val cost: Long = MediaConstants.DUST_UNIT / 100

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
        return SpellAction.Result(
            Spell(), cost, listOf()
        )
    }

    private class Spell : RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            MaculaServer.getMacula(ctx.player).clear()
            MaculaServer.syncContentToClient(ctx.player)
        }
    }
}
