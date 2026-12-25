package io.github.artynova.mediaworks.casting.pattern.macula

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import io.github.artynova.mediaworks.logic.macula.Macula
import io.github.artynova.mediaworks.logic.macula.MaculaServer
import io.github.artynova.mediaworks.casting.player

class OpMaculaDimensions : ConstMediaAction {
    override val argc: Int = 0

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val macula: Macula = MaculaServer.getMacula(ctx.player)
        return listOf(DoubleIota(macula.width.toDouble()), DoubleIota(macula.height.toDouble()))
    }
}
