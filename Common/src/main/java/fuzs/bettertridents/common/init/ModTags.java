package fuzs.bettertridents.common.init;

import fuzs.bettertridents.common.BetterTridents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> REPAIRS_TRIDENT = register("repairs_trident");

        private static TagKey<Item> register(String name) {
            return TagKey.create(Registries.ITEM, BetterTridents.id(name));
        }
    }
}
