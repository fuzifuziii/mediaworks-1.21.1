package io.github.artynova.mediaworks.port;

import at.petrak.hexcasting.api.casting.iota.DoubleIota;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import io.github.artynova.mediaworks.casting.pattern.macula.*;
import io.github.artynova.mediaworks.casting.pattern.misc.*;
import io.github.artynova.mediaworks.casting.pattern.projection.*;
import io.github.artynova.mediaworks.casting.pattern.spell.macula.*;
import io.github.artynova.mediaworks.casting.pattern.spell.great.OpAstralProjection;
import java.util.List;
import net.minecraft.world.InteractionHand;
import com.mojang.logging.LogUtils;
import io.github.artynova.mediaworks.MediaworksAbstractions;
import io.github.artynova.mediaworks.client.projection.AstralProjectionClient;
import io.github.artynova.mediaworks.effect.MediaworksEffects;
import io.github.artynova.mediaworks.enchantment.MediaworksEnchantments;
import io.github.artynova.mediaworks.item.MediaworksItems;
import io.github.artynova.mediaworks.logic.macula.MaculaServer;
import io.github.artynova.mediaworks.logic.macula.TextVisage;
import io.github.artynova.mediaworks.logic.macula.VisageEntry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Exercises real S2C/C2S payloads and rendering in an isolated, newly created world. */
public final class ClientGameSmokeTests {
    private static int ticks;
    private static int worldTicks;
    private static int worldFrames;
    private static int projectionFrames;
    private static int cloakFrames;
    private static boolean opening;
    private static String worldName;
    private static int originalDistance;
    private static boolean originalPause;
    private static CameraType originalCamera;
    private static boolean finished;
    private static volatile Throwable serverFailure;

    public static void register() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre event) -> {
            if (opening && !finished) net.minecraft.client.KeyMapping.releaseAll();
        });
        NeoForge.EVENT_BUS.addListener(ClientGameSmokeTests::tick);
        NeoForge.EVENT_BUS.addListener(ClientGameSmokeTests::render);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove event) -> {
            if (event.getEffect().equals(MediaworksEffects.projection()) && event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
                var projection = MediaworksAbstractions.getProjection(player);
                LogUtils.getLogger().info("Projection removed: body={}, origin={}, camera={}", player.position(), projection.getOrigin(), projection.getPosition());
            }
        });
        NeoForge.EVENT_BUS.addListener((software.bernie.geckolib.event.GeoRenderEvent.Armor.Post event) -> {
            if (event.getItemStack().is(MediaworksItems.MAGIC_CLOAK.get())) cloakFrames++;
        });
    }

    public static void openWorld() {
        if (opening) return;
        opening = true;
        var client = Minecraft.getInstance();
        originalDistance = client.options.renderDistance().get();
        originalPause = client.options.pauseOnLostFocus;
        originalCamera = client.options.getCameraType();
        client.options.renderDistance().set(2);
        client.options.pauseOnLostFocus = false;
        var rules = new GameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        var settings = new LevelSettings("Mediaworks port smoke test", GameType.CREATIVE, false,
                Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
        worldName = "mediaworks-port-smoke-" + System.currentTimeMillis();
        client.createWorldOpenFlows().createFreshLevel(worldName,
                settings, new WorldOptions(0L, false, false), WorldPresets::createNormalWorldDimensions, client.screen);
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        worldFrames++;
        if (AstralProjectionClient.isDissociated()) projectionFrames++;
    }

    private static void tick(ClientTickEvent.Post event) {
        if (finished) return;
        var client = Minecraft.getInstance();
        try {
            if (++ticks > 2400) throw new AssertionError("Timed out waiting for game smoke test");
            if (serverFailure != null) throw new AssertionError("Server-side game assertion", serverFailure);
            if (client.player == null || client.level == null || client.getSingleplayerServer() == null) return;
            worldTicks++;
            if (worldTicks == 20) {
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                onServer(player -> {
                    var cloak = new ItemStack(MediaworksItems.MAGIC_CLOAK.get());
                    cloak.set(DataComponents.DYED_COLOR, new DyedItemColor(0x8030D0, true));
                    cloak.enchant(player.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                            .getHolderOrThrow(MediaworksEnchantments.MEDIA_SHIELD), 4);
                    player.setItemSlot(EquipmentSlot.HEAD, cloak);
                    // Give the body stable footing regardless of the randomized spawn surface.
                    var floor = new net.minecraft.core.BlockPos(0, 110, 0);
                    for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++)
                        player.serverLevel().setBlockAndUpdate(floor.offset(x, 0, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                    player.teleportTo(0.5, 111, 0.5);
                    player.getAbilities().flying = true;
                    player.onUpdateAbilities();
                    player.getInventory().add(new ItemStack(Items.AMETHYST_SHARD, 64));
                    var macula = MaculaServer.getMacula(player);
                    var env = new StaffCastEnv(player, InteractionHand.MAIN_HAND);
                    var text = new OpVisageText(true).execute(List.of(new DoubleIota(300), new DoubleIota(40), new DoubleIota(42)), env).getFirst();
                    var freeText = new OpVisageText(false).execute(List.of(new DoubleIota(2)), env).getFirst();
                    var offset = new Vec3Iota(new net.minecraft.world.phys.Vec3(20, 20, 0));
                    var add = new OpMaculaAdd();
                    add.execute(List.of(offset, text), 2, env).getEffect().cast(env);
                    add.execute(List.of(offset, freeText, new DoubleIota(1)), 3, env).getEffect().cast(env);
                    check(macula.getContent().size() == 2, "bounded and unbounded text, both Macula add forms");
                    ((io.github.artynova.mediaworks.item.MagicCloakItem) cloak.getItem()).writeDatum(cloak, text);
                    check(new OpCloakRead().execute(List.of(), env).getFirst().equals(text), "read equipped cloak");
                    var available = new OpGetMedia().execute(List.of(), env).getFirst();
                    check(available instanceof DoubleIota amount && amount.getDouble() > 0 && available.equals(
                            new OpGetEntityMedia().execute(List.of(new EntityIota(player)), env).getFirst()), "player media queries");
                    check(new OpGetPosMedia().execute(List.of(new Vec3Iota(player.position())), env).getFirst() instanceof DoubleIota,
                            "position media query");
                });
            }
            if (worldTicks == 80) {
                check(worldFrames > 0, "world and equipped cloak rendered");
                check(cloakFrames > 0, "GeckoLib cloak render completed");
                check(client.player.getItemBySlot(EquipmentSlot.HEAD).is(MediaworksItems.MAGIC_CLOAK.get()), "cloak equipment synchronized");
                var book = vazkii.patchouli.common.book.BookRegistry.INSTANCE.books.get(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("hexcasting", "thehexbook"));
                check(book != null && !book.getContents().isErrored(), "Hex book builds with Mediaworks entries");
                check(book.getContents().entries.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("hexcasting", "items/magic_cloak")),
                        "cloak book entry loaded");
                client.options.setCameraType(CameraType.FIRST_PERSON);
                int width = client.getWindow().getGuiScaledWidth();
                int height = client.getWindow().getGuiScaledHeight();
                onServer(player -> {
                    var env = new StaffCastEnv(player, InteractionHand.MAIN_HAND);
                    check(new OpMaculaDimensions().execute(List.of(), env).equals(List.of(new DoubleIota(width), new DoubleIota(height))), "Macula client dimensions received");
                    var macula = MaculaServer.getMacula(player);
                    macula.trim();
                    check(macula.getContent().size() == 1, "only fleeting visage expired");
                    new OpMaculaClear().execute(List.of(), env).getEffect().cast(env);
                    check(macula.getContent().isEmpty(), "Macula clear");
                    var pattern = new PatternIota(at.petrak.hexcasting.common.lib.hex.HexActions.GET_CASTER.value().prototype());
                    new OpAstralProjection().execute(List.of(new DoubleIota(20)), env, pattern).getEffect().cast(env);
                    check(new OpAstralLook().execute(List.of(), env).getFirst() instanceof Vec3Iota
                            && new OpAstralPos().execute(List.of(), env).getFirst() instanceof Vec3Iota, "astral position and look actions");
                });
            }
            if (worldTicks == 120) {
                check(AstralProjectionClient.isDissociated(), "projection S2C starts camera");
                check(projectionFrames > 0, "projection shader, fog and HUD rendered");
                AstralProjectionClient.tryCast();
            }
            if (worldTicks == 123) {
                onServer(player -> check(MediaworksAbstractions.getProjection(player).getCooldown() > 0,
                        "projection C2S cast request handled"));
            }
            if (worldTicks == 140) AstralProjectionClient.initiateEarlyEnd();
            if (worldTicks == 170) {
                check(!AstralProjectionClient.isDissociated(), "projection C2S end and S2C camera restoration");
                check(client.getCameraEntity() == client.player, "player camera restored");
                onServer(player -> {
                    check(!MediaworksAbstractions.getProjection(player).isActive(), "server projection cleared");
                    player.addEffect(new MobEffectInstance(MediaworksEffects.projection(), 35));
                });
            }
            if (worldTicks == 185) check(AstralProjectionClient.isDissociated(), "short projection started");
            if (worldTicks == 225) {
                check(!AstralProjectionClient.isDissociated() && client.getCameraEntity() == client.player, "natural expiry restores camera");
                onServer(player -> {
                    var cloak = player.getItemBySlot(EquipmentSlot.HEAD);
                    var enchants = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
                    cloak.enchant(enchants.getHolderOrThrow(MediaworksEnchantments.LOCALE_MAGNIFICATION), 3);
                    cloak.enchant(enchants.getHolderOrThrow(MediaworksEnchantments.RECIPROCATION), 1);
                    var env = new StaffCastEnv(player, InteractionHand.MAIN_HAND);
                    check(env.getAmbitRadius() == 64, "Locale Magnification III extends casting range");
                    var macula = MaculaServer.getMacula(player);
                    macula.add(new VisageEntry(new TextVisage(Component.literal("Reciprocation")), Vec3i.ZERO, player.level().getGameTime(), -1));
                    var clear = new PatternIota(io.github.artynova.mediaworks.casting.pattern.MediaworksPatterns.MACULA_CLEAR);
                    ((io.github.artynova.mediaworks.item.MagicCloakItem) cloak.getItem()).writeDatum(cloak, clear);
                    player.setGameMode(GameType.SURVIVAL);
                    float health = player.getHealth();
                    int shards = player.getInventory().countItem(Items.AMETHYST_SHARD);
                    boolean hit = player.hurt(player.damageSources().cactus(), 5);
                    LogUtils.getLogger().info("Shield test: hit={}, health {} -> {}, shards {} -> {}, level={}, bypass={}", hit, health,
                            player.getHealth(), shards, player.getInventory().countItem(Items.AMETHYST_SHARD),
                            MediaworksEnchantments.level(player, cloak, MediaworksEnchantments.MEDIA_SHIELD),
                            player.damageSources().cactus().is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR));
                    check(player.getHealth() < health && player.getHealth() > health - 5
                            && player.getInventory().countItem(Items.AMETHYST_SHARD) < shards, "Media Shield absorbs damage and spends media");
                    check(macula.getContent().isEmpty(), "Reciprocation casts the stored pattern on damage");
                    player.setGameMode(GameType.CREATIVE);
                    macula.add(new VisageEntry(new TextVisage(Component.literal("Reload")), Vec3i.ZERO, player.level().getGameTime(), -1));
                });
            }
            if (worldTicks == 265) {
                onServer(player -> player.addEffect(new MobEffectInstance(MediaworksEffects.projection(), 600)));
            }
            if (worldTicks == 285) {
                check(AstralProjectionClient.isDissociated(), "projection active before saving");
                client.level.disconnect();
                client.disconnect();
                client.createWorldOpenFlows().openWorld(worldName, () -> { throw new AssertionError("failed to reopen test world"); });
            }
            if (worldTicks == 325) {
                check(AstralProjectionClient.isDissociated(), "projection camera restored on rejoin");
                onServer(player -> {
                    check(player.hasEffect(MediaworksEffects.projection()) && MediaworksAbstractions.getProjection(player).isActive(), "projection effect and attachment restored");
                    check(MaculaServer.getMacula(player).getContent().size() == 1, "Macula restored on rejoin");
                });
                AstralProjectionClient.initiateEarlyEnd();
            }
            if (worldTicks == 350) {
                check(!AstralProjectionClient.isDissociated(), "restored projection can end");
                finished = true;
                restoreOptions(client);
                client.level.disconnect();
                client.disconnect();
                LogUtils.getLogger().info("MEDIAWORKS_GAME_SMOKE_TESTS_PASSED");
                client.stop();
            }
        } catch (Throwable failure) {
            finished = true;
            if (opening) restoreOptions(client);
            LogUtils.getLogger().error("MEDIAWORKS_GAME_SMOKE_TESTS_FAILED", failure);
            if (client.level != null) client.level.disconnect();
            client.disconnect();
            client.stop();
        }
    }

    private static void restoreOptions(Minecraft client) {
        client.options.setCameraType(originalCamera);
        client.options.pauseOnLostFocus = originalPause;
        client.options.renderDistance().set(originalDistance);
    }

    private static void onServer(java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> action) {
        var client = Minecraft.getInstance();
        var id = client.player.getUUID();
        var server = client.getSingleplayerServer();
        server.execute(() -> {
            try {
                action.accept(java.util.Objects.requireNonNull(server.getPlayerList().getPlayer(id)));
            } catch (Throwable failure) {
                serverFailure = failure;
            }
        });
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        LogUtils.getLogger().info("Mediaworks game check passed: {}", message);
    }

    private ClientGameSmokeTests() {}
}
