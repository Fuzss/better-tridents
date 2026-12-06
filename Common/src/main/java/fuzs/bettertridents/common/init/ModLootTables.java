package fuzs.bettertridents.common.init;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.HashMap;
import java.util.Map;

public class ModLootTables {
    private static final Map<Identifier, ResourceKey<LootTable>> LOOT_TABLE_INJECTIONS = new HashMap<>();
    public static final ResourceKey<LootTable> ELDER_GUARDIAN_INJECTION = registerLootTableInjection(EntityTypes.ELDER_GUARDIAN.getDefaultLootTable()
            .orElseThrow());

    public static void bootstrap() {
        // NO-OP
    }

    private static ResourceKey<LootTable> registerLootTableInjection(ResourceKey<LootTable> originalKey) {
        ResourceKey<LootTable> updatedKey = ModRegistry.REGISTRIES.makeResourceKey(Registries.LOOT_TABLE,
                "inject/" + originalKey.identifier().getPath());
        LOOT_TABLE_INJECTIONS.put(originalKey.identifier(), updatedKey);
        return updatedKey;
    }

    public static void onLootTableLoad(Identifier identifier, LootTable.Builder lootTable, HolderGetter.Provider registries) {
        if (LOOT_TABLE_INJECTIONS.containsKey(identifier)) {
            lootTable.withPool(LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(NestedLootTable.lootTableReference(registries.lookupOrThrow(Registries.LOOT_TABLE)
                            .getOrThrow(LOOT_TABLE_INJECTIONS.get(identifier)))));
        }
    }
}
