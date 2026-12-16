package fuzs.villagemasquerade.common.init;

import fuzs.villagemasquerade.common.VillageMasquerade;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> CLOTHING_ITEM_TAG = register("clothing");
        public static final TagKey<Item> HEAD_CLOTHING_ITEM_TAG = register("head_clothing");
        public static final TagKey<Item> CHEST_CLOTHING_ITEM_TAG = register("chest_clothing");
        public static final TagKey<Item> LEG_CLOTHING_ITEM_TAG = register("leg_clothing");
        public static final TagKey<Item> WANDERING_TRADER_CLOTHING_ITEM_TAG = register("wandering_trader_clothing");
        public static final TagKey<Item> EVOKER_CLOTHING_ITEM_TAG = register("evoker_clothing");
        public static final TagKey<Item> PILLAGER_CLOTHING_ITEM_TAG = register("pillager_clothing");
        public static final TagKey<Item> VINDICATOR_CLOTHING_ITEM_TAG = register("vindicator_clothing");
        public static final TagKey<Item> WITCH_CLOTHING_ITEM_TAG = register("witch_clothing");
        public static final TagKey<Item> ENEMY_CLOTHING_ITEM_TAG = register("enemy_clothing");
        public static final TagKey<Item> SANTA_CLOTHING_ITEM_TAG = register("santa_clothing");

        private static TagKey<Item> register(String name) {
            return TagKey.create(Registries.ITEM, VillageMasquerade.id(name));
        }
    }

    public static class EntityTypes {
        public static final TagKey<EntityType<?>> FASHIONABLE_ENTITY_TYPE_TAG = register("fashionable");

        private static TagKey<EntityType<?>> register(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, VillageMasquerade.id(name));
        }
    }

    public static class MobEffects {
        public static final TagKey<MobEffect> WITCH_CLOTHING_RESISTANT_TO_MOB_EFFECT_TAG = register(
                "witch_clothing_resistant_to");

        private static TagKey<MobEffect> register(String name) {
            return TagKey.create(Registries.MOB_EFFECT, VillageMasquerade.id(name));
        }
    }
}
