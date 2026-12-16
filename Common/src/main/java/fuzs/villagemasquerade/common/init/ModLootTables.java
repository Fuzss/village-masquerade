package fuzs.villagemasquerade.common.init;

import fuzs.villagemasquerade.common.VillageMasquerade;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.HashMap;
import java.util.Map;

public class ModLootTables {
    static final Map<Identifier, ResourceKey<LootTable>> LOOT_TABLE_INJECTIONS = new HashMap<>();
    public static final ResourceKey<LootTable> IGLOO_CHEST_INJECTION = registerLootTableInjection(BuiltInLootTables.IGLOO_CHEST);
    public static final ResourceKey<LootTable> VILLAGE_PLAINS_HOUSE_INJECTION = registerLootTableInjection(
            BuiltInLootTables.VILLAGE_PLAINS_HOUSE);
    public static final ResourceKey<LootTable> VILLAGE_DESERT_HOUSE_INJECTION = registerLootTableInjection(
            BuiltInLootTables.VILLAGE_DESERT_HOUSE);
    public static final ResourceKey<LootTable> VILLAGE_SNOWY_HOUSE_INJECTION = registerLootTableInjection(
            BuiltInLootTables.VILLAGE_SNOWY_HOUSE);
    public static final ResourceKey<LootTable> VILLAGE_TAIGA_HOUSE_INJECTION = registerLootTableInjection(
            BuiltInLootTables.VILLAGE_TAIGA_HOUSE);
    public static final ResourceKey<LootTable> VILLAGE_SAVANNA_HOUSE_INJECTION = registerLootTableInjection(
            BuiltInLootTables.VILLAGE_SAVANNA_HOUSE);
    public static final ResourceKey<LootTable> EVOKER_INJECTION = registerLootTableInjection(EntityTypes.EVOKER.getDefaultLootTable()
            .orElseThrow());
    public static final ResourceKey<LootTable> VINDICATOR_INJECTION = registerLootTableInjection(EntityTypes.VINDICATOR.getDefaultLootTable()
            .orElseThrow());
    public static final ResourceKey<LootTable> PILLAGER_INJECTION = registerLootTableInjection(EntityTypes.PILLAGER.getDefaultLootTable()
            .orElseThrow());
    public static final ResourceKey<LootTable> WITCH_INJECTION = registerLootTableInjection(EntityTypes.WITCH.getDefaultLootTable()
            .orElseThrow());
    public static final ResourceKey<LootTable> IRON_GOLEM_INJECTION = registerLootTableInjection(EntityTypes.IRON_GOLEM.getDefaultLootTable()
            .orElseThrow());

    public static void bootstrap() {
        // NO-OP
    }

    static ResourceKey<LootTable> registerLootTableInjection(ResourceKey<LootTable> resourceKey) {
        ResourceKey<LootTable> newResourceKey = register("inject/" + resourceKey.identifier().getPath());
        LOOT_TABLE_INJECTIONS.put(resourceKey.identifier(), newResourceKey);
        return newResourceKey;
    }

    private static ResourceKey<LootTable> register(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, VillageMasquerade.id(path));
    }

    public static void onLootTableLoad(Identifier identifier, LootTable.Builder lootTable, HolderGetter.Provider registries) {
        if (LOOT_TABLE_INJECTIONS.containsKey(identifier)) {
            lootTable.withPool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(NestedLootTable.lootTableReference(registries.getOrThrow(LOOT_TABLE_INJECTIONS.get(identifier)))));
        }
    }
}
