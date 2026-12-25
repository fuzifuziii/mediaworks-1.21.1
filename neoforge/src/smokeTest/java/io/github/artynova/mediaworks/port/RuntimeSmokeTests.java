package io.github.artynova.mediaworks.port;

import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.iota.DoubleIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.lib.HexRegistries;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.github.artynova.mediaworks.MediaworksAbstractions;
import io.github.artynova.mediaworks.casting.ExtendedCastingContext;
import io.github.artynova.mediaworks.casting.iota.VisageIota;
import io.github.artynova.mediaworks.enchantment.MediaworksEnchantments;
import io.github.artynova.mediaworks.item.MagicCloakItem;
import io.github.artynova.mediaworks.item.MediaworksItems;
import io.github.artynova.mediaworks.logic.macula.TextVisage;
import io.github.artynova.mediaworks.logic.macula.VisageEntry;
import io.github.artynova.mediaworks.logic.projection.AstralPosition;
import io.github.artynova.mediaworks.logic.projection.AstralProjection;
import io.github.artynova.mediaworks.logic.macula.Macula;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.List;
import java.util.UUID;

@Mod("mediaworks_port_tests")
public final class RuntimeSmokeTests {
    public RuntimeSmokeTests() {
        NeoForge.EVENT_BUS.addListener(this::run);
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT)
            ClientRuntimeSmokeTests.register();
    }

    private void run(ServerStartedEvent event) {
        var server = event.getServer();
        if (!server.isDedicatedServer()) return;
        try {
            var level = server.overworld();
            var player = FakePlayerFactory.get(level, new GameProfile(UUID.fromString("8395b7ca-6b1c-437e-b00c-ceb54b1dfd32"), "MediaworksTest"));
            check(new StaffCastEnv(player, InteractionHand.MAIN_HAND) instanceof ExtendedCastingContext,
                    "CastingEnvironment mixin is applied");

            var cloak = new ItemStack(MediaworksItems.MAGIC_CLOAK.get());
            check(IXplatAbstractions.INSTANCE.findHexHolder(cloak) != null, "cloak hex capability");
            check(IXplatAbstractions.INSTANCE.findDataHolder(cloak) != null, "cloak iota capability");
            var program = List.<Iota>of(new DoubleIota(42));
            var item = (MagicCloakItem) cloak.getItem();
            item.writeHex(cloak, program, at.petrak.hexcasting.api.pigment.FrozenPigment.DEFAULT.get(), 0);
            check(item.hasHex(cloak) && item.getHex(cloak, level).size() == 1, "cloak program round trip");
            var savedCloak = ItemStack.parse(server.registryAccess(), cloak.save(server.registryAccess())).orElseThrow();
            check(program.equals(item.getHex(savedCloak, level)), "cloak program survives item NBT serialization");
            var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
            try {
                ItemStack.STREAM_CODEC.encode(buffer, cloak);
                var syncedCloak = ItemStack.STREAM_CODEC.decode(buffer);
                check(program.equals(item.getHex(syncedCloak, level)), "cloak program survives item network serialization");
                var pigment = item.getPigment(cloak);
                var syncedPigment = item.getPigment(syncedCloak);
                check(pigment.owner().equals(syncedPigment.owner()) && ItemStack.matches(pigment.item(), syncedPigment.item()),
                        "cloak pigment survives item network serialization");
            } finally {
                buffer.release();
            }
            item.clearHex(savedCloak);
            check(!item.hasHex(savedCloak) && item.readIota(savedCloak) == null, "clear cloak program");
            check(item.hasHex(cloak), "clearing a deserialized cloak does not mutate the original");

            var shulker = new ItemStack(Items.SHULKER_BOX);
            shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.AMETHYST_SHARD, 3))));
            var media = IXplatAbstractions.INSTANCE.findMediaHolder(shulker);
            check(media != null, "shulker media capability");
            long before = media.withdrawMedia(-1, true);
            check(before > 0, "shulker contains media");
            check(media.withdrawMedia(MediaConstants.SHARD_UNIT, true) == MediaConstants.SHARD_UNIT, "simulate withdrawal");
            check(media.withdrawMedia(-1, true) == before, "simulation does not mutate container");
            check(media.withdrawMedia(MediaConstants.SHARD_UNIT, false) == MediaConstants.SHARD_UNIT, "real withdrawal");
            check(media.withdrawMedia(-1, true) == before - MediaConstants.SHARD_UNIT, "component persists withdrawal");
            var battery = new ItemStack(at.petrak.hexcasting.common.lib.HexItems.BATTERY.get());
            long capacity = (long) Integer.MAX_VALUE + 500000;
            battery.set(at.petrak.hexcasting.common.lib.HexDataComponents.MEDIA_MAX.get(), capacity);
            battery.set(at.petrak.hexcasting.common.lib.HexDataComponents.MEDIA.get(), capacity);
            shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(battery, ItemStack.EMPTY, battery.copy())));
            check(media.withdrawMedia(-1, true) == 2 * capacity, "two batteries exceed 32-bit media without overflow");
            check(media.withdrawMedia(capacity + 100, false) == capacity + 100 && media.getMedia() == capacity - 100,
                    "64-bit container withdrawal across slots");
            check(media.withdrawMedia(-1, false) == capacity - 100 && media.getMedia() == 0, "drain entire container");
            if (net.neoforged.fml.ModList.get().isLoaded("supplementaries")) {
                var sack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(
                        io.github.artynova.mediaworks.interop.supplementaries.SackMediaHolder.SACK_ID).orElseThrow());
                sack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.AMETHYST_SHARD, 3))));
                var sackMedia = IXplatAbstractions.INSTANCE.findMediaHolder(sack);
                check(sackMedia != null && sackMedia.withdrawMedia(MediaConstants.SHARD_UNIT, false) == MediaConstants.SHARD_UNIT
                        && sackMedia.getMedia() == 2 * MediaConstants.SHARD_UNIT, "Supplementaries sack capability and component withdrawal");
            }

            var visage = new TextVisage(Component.literal("Макула smoke test"), 200, 40);
            var visageIota = new VisageIota(visage);
            var encoded = IotaType.TYPED_CODEC.encodeStart(NbtOps.INSTANCE, visageIota).getOrThrow();
            var decoded = IotaType.TYPED_CODEC.parse(NbtOps.INSTANCE, encoded).getOrThrow();
            check(decoded instanceof VisageIota read && read.getVisage().equals(visage), "typed Visage codec");
            var stream = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
            try {
                IotaType.TYPED_STREAM_CODEC.encode(stream, visageIota);
                check(IotaType.TYPED_STREAM_CODEC.decode(stream) instanceof VisageIota received
                        && received.getVisage().equals(visage) && !stream.isReadable(), "typed Visage network codec");
            } finally { stream.release(); }
            var damaged = io.github.artynova.mediaworks.logic.macula.VisageSerializer.serializeVisage(visage);
            damaged.getCompound("data").putString("text", "{broken");
            check(!VisageIota.deserialize(damaged).getVisage().equals(visage), "invalid text falls back to garbage visage");
            var holder = IXplatAbstractions.INSTANCE.findDataHolder(cloak);
            check(holder.writeIota(visageIota, false), "cloak iota capability accepts Visage");
            check(item.readIota(cloak) instanceof VisageIota, "cloak iota capability writes Visage");
            savedCloak = ItemStack.parse(server.registryAccess(), cloak.save(server.registryAccess())).orElseThrow();
            check(item.readIota(savedCloak) instanceof VisageIota read && read.getVisage().equals(visage),
                    "cloak Visage survives item NBT serialization");

            var macula = MediaworksAbstractions.getMacula(player);
            macula.add(new VisageEntry(visage, new Vec3i(-30, 20, 0), level.getGameTime(), -1));
            var tag = new CompoundTag();
            macula.writeToNbt(tag);
            var restoredMacula = new Macula(player);
            restoredMacula.readFromNbt(tag);
            check(restoredMacula.getContent().size() == macula.getContent().size(), "Macula persistence");
            var entries = tag.getList("content", 10);
            var badEntry = entries.getCompound(0).copy();
            badEntry.putLong("end_time", -10);
            entries.add(0, badEntry);
            restoredMacula.readFromNbt(tag);
            check(restoredMacula.getContent().size() == 1, "skip invalid lifetime while retaining valid visages");

            var projection = MediaworksAbstractions.getProjection(player);
            var position = new AstralPosition(new Vec3(-10.25, 80.5, 3), 90, -45);
            projection.setOrigin(new Vec3(0, 80, 0));
            projection.setPosition(position);
            projection.setIota(visageIota);
            tag = new CompoundTag();
            projection.writeToNbt(tag);
            var restoredProjection = new AstralProjection(player);
            restoredProjection.readFromNbt(tag);
            check(position.equals(restoredProjection.getPosition()), "projection position persistence");
            check(restoredProjection.getIota() instanceof VisageIota, "projection ravenmind persistence");
            var playerTag = player.saveWithoutId(new CompoundTag());
            var restoredPlayer = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "MediaworksCopy"));
            restoredPlayer.load(playerTag);
            check(MediaworksAbstractions.getMacula(restoredPlayer).getContent().size() == 1
                    && position.equals(MediaworksAbstractions.getProjection(restoredPlayer).getPosition()), "NeoForge player attachment save/load");
            tag.remove("astral_origin");
            restoredProjection.readFromNbt(tag);
            check(!restoredProjection.isActive() && restoredProjection.getIota() == null, "discard incomplete projection");
            projection.end();

            var enchantments = server.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            for (var key : List.of(MediaworksEnchantments.RECIPROCATION, MediaworksEnchantments.MEDIA_SHIELD,
                    MediaworksEnchantments.LOCALE_MAGNIFICATION)) {
                check(enchantments.getHolderOrThrow(key).value().isSupportedItem(cloak), "enchantment " + key.location());
            }
            var actions = server.registryAccess().registryOrThrow(HexRegistries.ACTION);
            check(!enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION).value().isSupportedItem(cloak), "cloak excludes protection");
            check(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING).value().isSupportedItem(cloak), "cloak supports unbreaking");
            check(cloak.is(net.minecraft.tags.ItemTags.DYEABLE) && net.minecraft.core.cauldron.CauldronInteraction.WATER.map().containsKey(item), "cloak dyeing and washing registered");
            for (var entry : io.github.artynova.mediaworks.casting.pattern.MediaworksPatterns.PATTERNS) {
                check(actions.containsKey(entry.getSecond()) && actions.stream().filter(action -> action.prototype().getSignature()
                        .equals(entry.getFirst().getSignature())).count() == 1, "unique action " + entry.getSecond());
            }
            check(actions.containsKey(id("astral_projection")), "astral action registration");
            check(actions.containsKey(id("macula/add")), "macula action registration");
            var loot = server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id("colored_magic_cloak")));
            check(loot != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "cloak loot table loaded");
            var city = server.reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.ANCIENT_CITY);
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            boolean generated = false;
            for (long seed = 1; seed <= 128 && !generated; seed++)
                generated = city.getRandomItems(params, seed).stream().anyMatch(stack -> stack.is(item));
            check(generated, "vanilla ancient city loot actually generates a cloak");
            check(server.getAdvancements().get(id("find_cloak")) != null, "cloak advancement loaded");
            LogUtils.getLogger().info("MEDIAWORKS_SMOKE_TESTS_PASSED");
        } catch (Throwable failure) {
            LogUtils.getLogger().error("MEDIAWORKS_SMOKE_TESTS_FAILED", failure);
            throw new IllegalStateException("Mediaworks runtime smoke tests failed", failure);
        } finally {
            server.halt(false);
        }
    }

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("mediaworks", path); }
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        LogUtils.getLogger().info("Mediaworks runtime check passed: {}", message);
    }
}
