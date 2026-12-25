package io.github.artynova.mediaworks.api.casting

import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.Iota

/** Variable-arity spell, using Hex's own stack, media and side-effect handling. */
interface OverloadedSpellAction : Action {
    fun argc(allArgs: List<Iota>): Int
    fun hasCastingSound(ctx: CastingEnvironment): Boolean = true
    fun awardsCastingStat(ctx: CastingEnvironment): Boolean = true
    fun execute(args: List<Iota>, argc: Int, ctx: CastingEnvironment): SpellAction.Result

    override fun operate(
        env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation
    ): OperationResult {
        val owner = this
        val argumentCount = argc(image.stack)
        val action = object : SpellAction {
            override val argc = argumentCount
            override fun hasCastingSound(env: CastingEnvironment) = owner.hasCastingSound(env)
            override fun awardsCastingStat(env: CastingEnvironment) = owner.awardsCastingStat(env)
            override fun execute(args: List<Iota>, env: CastingEnvironment) = owner.execute(args, argc, env)
        }
        return action.operate(env, image, continuation)
    }
}
