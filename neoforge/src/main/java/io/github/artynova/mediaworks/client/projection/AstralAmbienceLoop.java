package io.github.artynova.mediaworks.client.projection;

import io.github.artynova.mediaworks.sound.MediaworksSounds;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

@OnlyIn(Dist.CLIENT)
public class AstralAmbienceLoop extends AbstractTickableSoundInstance {
    private final LocalPlayer player;

    public AstralAmbienceLoop(LocalPlayer player) {
        super(MediaworksSounds.PROJECTION_AMBIANCE.get(), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.player = player;
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0f;
        this.relative = true;
    }

    @Override
    public void tick() {
        if (this.player.isRemoved() || !AstralProjectionClient.isDissociated()) {
            this.stop();
        }
    }

}
