package io.github.artynova.mediaworks.casting.pattern.misc

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import io.github.artynova.mediaworks.util.MediaUtils

class OpGetMedia : ConstMediaAction {
    override val argc: Int = 0
    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        return (MediaUtils.getAvailableContextMedia(ctx).toDouble() / MediaConstants.DUST_UNIT).asActionResult
    }
}