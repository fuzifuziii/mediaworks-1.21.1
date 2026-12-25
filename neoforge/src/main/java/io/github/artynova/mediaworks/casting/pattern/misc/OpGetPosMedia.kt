package io.github.artynova.mediaworks.casting.pattern.misc

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import io.github.artynova.mediaworks.util.MediaUtils

class OpGetPosMedia : ConstMediaAction {
    override val argc: Int = 1

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val vec = args.getVec3(0, argc)
        return (MediaUtils.getPosMedia(vec, ctx.world).toDouble() / MediaConstants.DUST_UNIT).asActionResult
    }
}