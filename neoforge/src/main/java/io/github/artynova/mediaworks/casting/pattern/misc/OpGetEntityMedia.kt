package io.github.artynova.mediaworks.casting.pattern.misc

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import io.github.artynova.mediaworks.util.MediaUtils

class OpGetEntityMedia : ConstMediaAction {
    override val argc: Int = 1

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val entity = args.getEntity(ctx.world, 0, argc)
        return (MediaUtils.getEntityMedia(entity).toDouble() / MediaConstants.DUST_UNIT).asActionResult
    }
}
