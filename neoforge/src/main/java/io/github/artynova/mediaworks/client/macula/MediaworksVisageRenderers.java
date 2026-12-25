package io.github.artynova.mediaworks.client.macula;

import io.github.artynova.mediaworks.api.client.macula.VisageRenderers;
import io.github.artynova.mediaworks.logic.macula.TextVisage;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class MediaworksVisageRenderers {
    public static void init() {
        VisageRenderers.register(TextVisage.TYPE, TextVisageRenderer::new);
    }
}
