package io.github.artynova.mediaworks.casting

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import net.minecraft.server.level.ServerPlayer

/** These HUD/projection actions only make sense for an actual player. */
val CastingEnvironment.player: ServerPlayer
    get() = castingEntity as? ServerPlayer ?: throw MishapBadCaster()
