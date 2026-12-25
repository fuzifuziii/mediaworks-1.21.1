package io.github.artynova.mediaworks.casting.pattern.projection

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import io.github.artynova.mediaworks.logic.projection.AstralProjectionServer
import net.minecraft.world.phys.Vec3
import io.github.artynova.mediaworks.casting.player

class OpAstralPos : ConstMediaAction {
    override val argc: Int = 0

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val coords: Vec3? = AstralProjectionServer.getProjection(ctx.player).position?.coordinates
        if (coords == null) return listOf(NullIota())
        return Vec3(coords.x, coords.y + ctx.player.eyeHeight, coords.z).asActionResult
    }
}
