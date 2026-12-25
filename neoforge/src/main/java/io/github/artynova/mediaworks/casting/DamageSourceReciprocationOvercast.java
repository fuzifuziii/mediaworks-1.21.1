package io.github.artynova.mediaworks.casting;

import net.minecraft.world.damagesource.DamageSource;

/** Carries the recursion depth while preserving Hex's registered overcast type. */
public class DamageSourceReciprocationOvercast extends DamageSource {
    private final int reps;
    public DamageSourceReciprocationOvercast(DamageSource original, int reps) {
        super(original.typeHolder(), original.getDirectEntity(), original.getEntity(), original.getSourcePosition());
        this.reps = reps;
    }
    public int getReps() { return reps; }
}
