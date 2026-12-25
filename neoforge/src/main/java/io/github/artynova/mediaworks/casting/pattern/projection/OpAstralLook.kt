package io.github.artynova.mediaworks.casting.pattern.projection

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import io.github.artynova.mediaworks.logic.projection.AstralPosition
import io.github.artynova.mediaworks.logic.projection.AstralProjectionServer
import io.github.artynova.mediaworks.util.MathUtils
import io.github.artynova.mediaworks.casting.player

class OpAstralLook : ConstMediaAction {
    override val argc: Int = 0

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val position: AstralPosition? = AstralProjectionServer.getProjection(ctx.player).position
        if (position == null) return listOf(NullIota())
        return MathUtils.getRotationVector(position.pitch, position.yaw).asActionResult
    }
}
