package io.github.artynova.mediaworks.misc;

import dev.architectury.event.events.common.LootEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.resources.ResourceLocation;

import static io.github.artynova.mediaworks.api.MediaworksAPI.id;

public class LootTableModifiers {
    public static final ResourceLocation ANCIENT_CITY_ADDITIONS = id("chests/ancient_city_additions");
    public static final int ANCIENT_CITY_ADDITIONS_WEIGHT = 14;

    public static void injectCloakLoot(ResourceKey<LootTable> id, LootEvent.LootTableModificationContext context, boolean builtin) {
        if (!builtin) return;
        if (!BuiltInLootTables.ANCIENT_CITY.equals(id)) return;
        LootPoolEntryContainer.Builder<?> entryBuilder = NestedLootTable.lootTableReference(ResourceKey.create(Registries.LOOT_TABLE, ANCIENT_CITY_ADDITIONS)).setWeight(ANCIENT_CITY_ADDITIONS_WEIGHT);
        context.addPool(LootPool.lootPool().add(entryBuilder));
    }
}
