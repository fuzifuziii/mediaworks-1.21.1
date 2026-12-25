package io.github.artynova.mediaworks.casting.pattern.macula

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getPositiveDouble
import at.petrak.hexcasting.api.casting.iota.Iota
import io.github.artynova.mediaworks.casting.pattern.asActionResult
import io.github.artynova.mediaworks.logic.macula.TextVisage
import net.minecraft.network.chat.Component
import kotlin.math.roundToInt

class OpVisageText(val bounded: Boolean) : ConstMediaAction {
    override val argc: Int = if (bounded) 3 else 1

    override fun execute(args: List<Iota>, ctx: CastingEnvironment): List<Iota> {
        val width: Int = if (bounded) args.getPositiveDouble(0, argc).roundToInt() else TextVisage.UNLIMITED_SIZE
        val height: Int = if (bounded) args.getPositiveDouble(1, argc).roundToInt() else TextVisage.UNLIMITED_SIZE

        val text: Component = TextVisage.captureText(args.get(argc - 1))
        val visage = if (bounded) TextVisage(text, width, height) else TextVisage(text)

        return visage.asActionResult()
    }
}