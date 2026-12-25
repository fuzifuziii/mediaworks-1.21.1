package io.github.artynova.mediaworks.item;

import at.petrak.hexcasting.api.addldata.ADHexHolder;
import at.petrak.hexcasting.api.item.HexHolderItem;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import io.github.artynova.mediaworks.api.logic.media.MediaDiscoveryHandler;
import io.github.artynova.mediaworks.api.logic.media.PackagedHexData;
import io.github.artynova.mediaworks.util.HexUtils;
import io.github.artynova.mediaworks.neoforge.MediaworksDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class MagicCloakItem extends ArmorItem implements GeoItem, IotaHolderItem, HexHolderItem {
    public static final int DEFAULT_COLOR = 0x5B4533;
    private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

    public MagicCloakItem() {
        super(MagicCloakMaterial.CLOAK.get(), Type.HELMET, new Properties().durability(432).rarity(Rarity.UNCOMMON));
    }

    public static void initPackagedHexDiscovery() {
        MediaDiscoveryHandler.addCustomPackagedHexDiscoverer(vm -> {
            ItemStack stack = HexUtils.extend(vm.getEnv()).mediaworks$getForcedCastingStack();
            if (stack == null || !stack.is(MediaworksItems.MAGIC_CLOAK.get())) return null;
            ADHexHolder hex = IXplatAbstractions.INSTANCE.findHexHolder(stack);
            return hex == null ? null : new PackagedHexData(hex, IXplatAbstractions.INSTANCE.findMediaHolder(stack));
        });
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        IotaHolderItem.appendHoverText(this, stack, tooltip, flag);
    }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "controller", 20, state -> PlayState.STOP));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return animationCache; }
    @Override public void createGeoRenderer(java.util.function.Consumer<software.bernie.geckolib.animatable.client.GeoRenderProvider> consumer) {
        consumer.accept(io.github.artynova.mediaworks.client.MediaworksClientRegistration.createCloakRenderProvider());
    }
    @Override public boolean writeable(ItemStack stack) { return true; }
    @Override public boolean canWrite(ItemStack stack, @Nullable Iota iota) { return true; }
    @Override public @Nullable Iota readIota(ItemStack stack) {
        CloakDatum datum = stack.get(MediaworksDataComponents.CLOAK_DATUM.get());
        return datum == null ? stack.get(HexDataComponents.IOTA_HOLDER_IOTA.get()) : datum.iota();
    }
    @Override public Iota emptyIota(ItemStack stack) { return new NullIota(); }
    @Override public void writeDatum(ItemStack stack, @Nullable Iota iota) {
        stack.remove(HexDataComponents.IOTA_HOLDER_IOTA.get());
        if (iota == null) stack.remove(MediaworksDataComponents.CLOAK_DATUM.get());
        else stack.set(MediaworksDataComponents.CLOAK_DATUM.get(), new CloakDatum(iota));
    }
    @Override public boolean canDrawMediaFromInventory(ItemStack stack) { return true; }
    @Override public boolean hasHex(ItemStack stack) { return readIota(stack) != null; }
    @Override public @Nullable List<Iota> getHex(ItemStack stack, ServerLevel world) {
        Iota iota = readIota(stack);
        if (iota == null) return null;
        return iota instanceof ListIota list ? List.copyOf(list.getList()) : List.of(iota);
    }
    @Override public void writeHex(ItemStack stack, List<Iota> program, FrozenPigment pigment, long media) {
        writeDatum(stack, new ListIota(program));
        stack.set(HexDataComponents.PIGMENT.get(), pigment);
    }
    @Override public FrozenPigment getPigment(ItemStack stack) {
        return stack.getOrDefault(HexDataComponents.PIGMENT.get(), FrozenPigment.DEFAULT.get());
    }
    @Override public void clearHex(ItemStack stack) {
        writeDatum(stack, null);
        stack.remove(HexDataComponents.PIGMENT.get());
    }
    @Override public long getMedia(ItemStack stack) { return 0; }
    @Override public long getMaxMedia(ItemStack stack) { return 0; }
    @Override public void setMedia(ItemStack stack, long media) { }
    @Override public boolean canProvideMedia(ItemStack stack) { return false; }
    @Override public boolean canRecharge(ItemStack stack) { return false; }
    @Override public int getColor(ItemStack stack) { return DyedItemColor.getOrDefault(stack, DEFAULT_COLOR); }
}
