package io.github.artynova.mediaworks.api.casting

import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.common.lib.hex.HexImageComponents

/** SpellAction with access to the immutable VM image's ravenmind component. */
interface RavenmindSpellAction : SpellAction {
    fun execute(args: List<Iota>, ctx: CastingEnvironment, ravenmind: Iota?): SpellAction.Result

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result =
        execute(args, env, null)

    override fun executeWithImage(
        args: List<Iota>, env: CastingEnvironment, image: CastingImage
    ): SpellAction.Result = execute(args, env, image.getComponent(HexImageComponents.RAVENMIND.get()))
}
