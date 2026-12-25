package io.github.artynova.mediaworks.casting.pattern;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.common.lib.HexRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import io.github.artynova.mediaworks.casting.pattern.macula.OpMaculaDimensions;
import io.github.artynova.mediaworks.casting.pattern.macula.OpVisageText;
import io.github.artynova.mediaworks.casting.pattern.misc.OpCloakRead;
import io.github.artynova.mediaworks.casting.pattern.misc.OpGetEntityMedia;
import io.github.artynova.mediaworks.casting.pattern.misc.OpGetMedia;
import io.github.artynova.mediaworks.casting.pattern.misc.OpGetPosMedia;
import io.github.artynova.mediaworks.casting.pattern.projection.OpAstralLook;
import io.github.artynova.mediaworks.casting.pattern.projection.OpAstralPos;
import io.github.artynova.mediaworks.casting.pattern.spell.great.OpAstralProjection;
import io.github.artynova.mediaworks.casting.pattern.spell.macula.OpMaculaAdd;
import io.github.artynova.mediaworks.casting.pattern.spell.macula.OpMaculaClear;
import kotlin.Triple;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public class MediaworksPatterns {
    public static List<Triple<HexPattern, ResourceLocation, Action>> PATTERNS = new ArrayList<>();
    public static List<Triple<HexPattern, ResourceLocation, Action>> PER_WORLD_PATTERNS = new ArrayList<>();
    public static HexPattern ASTRAL_PROJECTION = register(HexPattern.fromAngleString("qdadwewewdadeadwddaaedqdeddew", HexDir.NORTH_WEST), "astral_projection", new OpAstralProjection(), true);
    public static HexPattern ASTRAL_POS = register(HexPattern.fromAngleString("qaqqqqaq", HexDir.NORTH_EAST), "astral_pos", new OpAstralPos());
    public static HexPattern ASTRAL_LOOK = register(HexPattern.fromAngleString("waawaq", HexDir.NORTH_EAST), "astral_look", new OpAstralLook());
    public static HexPattern MACULA_ADD = register(HexPattern.fromAngleString("wddaaddw", HexDir.NORTH_WEST), "macula/add", new OpMaculaAdd());
    public static HexPattern MACULA_CLEAR = register(HexPattern.fromAngleString("awawa", HexDir.WEST), "macula/clear", new OpMaculaClear());
    public static HexPattern MACULA_DIMENSIONS = register(HexPattern.fromAngleString("aawawaa", HexDir.NORTH_EAST), "macula/dimensions", new OpMaculaDimensions());
    public static HexPattern VISAGE_TEXT_UNBOUNDED = register(HexPattern.fromAngleString("aaqdwdwd", HexDir.NORTH_EAST), "visage/text/unbounded", new OpVisageText(false));
    public static HexPattern VISAGE_TEXT_BOUNDED = register(HexPattern.fromAngleString("aaqdwdwde", HexDir.NORTH_EAST), "visage/text/bounded", new OpVisageText(true));
    // Hex 0.12 owns "dde". Keep the Mediaworks inventory-only query distinct.
    public static HexPattern GET_MEDIA = register(HexPattern.fromAngleString("ddeq", HexDir.WEST), "get_media", new OpGetMedia());
    public static HexPattern GET_ENTITY_MEDIA = register(HexPattern.fromAngleString("ddew", HexDir.WEST), "get_entity_media", new OpGetEntityMedia());
    public static HexPattern GET_POS_MEDIA = register(HexPattern.fromAngleString("ddewa", HexDir.WEST), "get_pos_media", new OpGetPosMedia());
    public static HexPattern CLOAK_READ = register(HexPattern.fromAngleString("adda", HexDir.EAST), "cloak/read", new OpCloakRead());

    public static void init() {
        // Class initialization collects prototypes; registration runs on the mod bus.
    }

    public static void register(RegisterEvent event) {
        event.register(HexRegistries.ACTION, helper -> {
            for (var entry : PATTERNS)
                helper.register(entry.getSecond(), new ActionRegistryEntry(entry.getFirst(), entry.getThird()));
            for (var entry : PER_WORLD_PATTERNS)
                helper.register(entry.getSecond(), new ActionRegistryEntry(entry.getFirst(), entry.getThird()));
        });
    }

    private static HexPattern register(HexPattern pattern, String name, Action action) {
        return register(pattern, name, action, false);
    }

    private static HexPattern register(HexPattern pattern, String name, Action action, boolean perWorld) {
        Triple<HexPattern, ResourceLocation, Action> triple = new Triple<>(pattern, id(name), action);
        if (perWorld) PER_WORLD_PATTERNS.add(triple);
        else PATTERNS.add(triple);
        return pattern;
    }
}
