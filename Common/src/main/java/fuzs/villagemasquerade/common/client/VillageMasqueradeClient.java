package fuzs.villagemasquerade.common.client;

import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInBlockModelsContext;
import fuzs.puzzleslib.common.api.client.core.v1.context.LayerDefinitionsContext;
import fuzs.puzzleslib.common.api.client.core.v1.context.SkullRenderersContext;
import fuzs.puzzleslib.common.api.client.event.v1.renderer.AddLivingEntityRenderLayersCallback;
import fuzs.puzzleslib.common.api.client.gui.v2.tooltip.ItemTooltipRegistry;
import fuzs.puzzleslib.common.api.init.v4.ContentRegistrationHelper;
import fuzs.villagemasquerade.common.VillageMasquerade;
import fuzs.villagemasquerade.common.client.handler.EquipmentRenderingHandler;
import fuzs.villagemasquerade.common.client.init.ModEnumConstants;
import fuzs.villagemasquerade.common.client.model.BabyModelTransform;
import fuzs.villagemasquerade.common.client.model.ClothingModel;
import fuzs.villagemasquerade.common.client.model.HatModel;
import fuzs.villagemasquerade.common.client.model.VillagerHeadModel;
import fuzs.villagemasquerade.common.client.model.geom.ModModelLayers;
import fuzs.villagemasquerade.common.init.ModBlocks;
import fuzs.villagemasquerade.common.init.ModRegistry;
import fuzs.villagemasquerade.common.init.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.object.skull.SkullModel;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.special.SkullSpecialRenderer;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.function.Consumer;

public class VillageMasqueradeClient implements ClientModConstructor {
    public static final String VILLAGER_CLOTHING_DESCRIPTION_KEY = ContentRegistrationHelper.getTranslationKey(
            ResourceKey.create(Registries.ITEM, VillageMasquerade.id("villager_clothing.description")));
    public static final String ENEMY_CLOTHING_DESCRIPTION_KEY = ContentRegistrationHelper.getTranslationKey(
            ResourceKey.create(Registries.ITEM, VillageMasquerade.id("enemy_clothing.description")));
    public static final String WANDERING_TRADER_CLOTHING_DESCRIPTION_KEY = ContentRegistrationHelper.getTranslationKey(
            ResourceKey.create(Registries.ITEM, VillageMasquerade.id("wandering_trader_clothing.description")));
    private static final MeshTransformer HUSK_TRANSFORMER = MeshTransformer.scaling(1.0625F);
    private static final MeshTransformer WITHER_SKELETON_TRANSFORMER = MeshTransformer.scaling(1.2F);
    private static final MeshTransformer BABY_TRANSFORMER = new BabyModelTransform(true, 16.0F, 0.0F, 2.0F, 2.0F, 24.0F, Set.of("head"));

    @Override
    public void onConstructMod() {
        registerEventHandlers();
    }

    private static void registerEventHandlers() {
        AddLivingEntityRenderLayersCallback.EVENT.register(EquipmentRenderingHandler::addLivingEntityRenderLayers);
    }

    @Override
    public void onClientSetup() {
        ModEnumConstants.bootstrap();
        ItemTooltipRegistry.ITEM.registerItemTooltip((ItemStack itemStack) -> itemStack.has(ModRegistry.VILLAGER_PROFESSION_DATA_COMPONENT_TYPE.value()),
                (ItemStack itemStack, Item.TooltipContext tooltipContext, TooltipFlag tooltipFlag, @Nullable Player player, Consumer<Component> tooltipLineConsumer) -> {
                    ResourceKey<VillagerProfession> resourceKey = itemStack.get(ModRegistry.VILLAGER_PROFESSION_DATA_COMPONENT_TYPE.value());
                    Holder.Reference<VillagerProfession> holder = tooltipContext.registries()
                            .lookupOrThrow(Registries.VILLAGER_PROFESSION)
                            .getOrThrow(resourceKey);
                    tooltipLineConsumer.accept(Component.translatable(VILLAGER_CLOTHING_DESCRIPTION_KEY,
                            holder.value().name()).withStyle(ChatFormatting.GOLD));
                });
        ItemTooltipRegistry.ITEM.registerItemTooltip(ModTags.Items.ENEMY_CLOTHING_ITEM_TAG,
                Component.translatable(ENEMY_CLOTHING_DESCRIPTION_KEY).withStyle(ChatFormatting.GOLD));
        ItemTooltipRegistry.ITEM.registerItemTooltip(ModTags.Items.WANDERING_TRADER_CLOTHING_ITEM_TAG,
                Component.translatable(WANDERING_TRADER_CLOTHING_DESCRIPTION_KEY).withStyle(ChatFormatting.GOLD));
    }

    @Override
    public void onRegisterLayerDefinitions(LayerDefinitionsContext context) {
        context.registerLayerDefinition(ModModelLayers.VILLAGER_HEAD,
                () -> LayerDefinition.create(VillagerHeadModel.createVillagerHeadModel(), 64, 64));
        context.registerLayerDefinition(ModModelLayers.IRON_GOLEM_HEAD,
                () -> LayerDefinition.create(VillagerHeadModel.createVillagerHeadModel(), 128, 128));
        context.registerLayerDefinition(ModModelLayers.ILLAGER_HEAD,
                () -> LayerDefinition.create(VillagerHeadModel.createVillagerHeadModel(), 64, 64));
        context.registerArmorDefinition(ModModelLayers.HUMANOID_CLOTHING, ClothingModel::createArmorLayerSet);
        context.registerArmorDefinition(ModModelLayers.HUMANOID_BABY_CLOTHING,
                () -> ClothingModel.createArmorLayerSet().map((LayerDefinition layerDefinition) -> {
                    return layerDefinition.apply(BABY_TRANSFORMER);
                }));
        context.registerLayerDefinition(ModModelLayers.HUMANOID_WITCH_HAT, HatModel::createWitchHatLayer);
        context.registerLayerDefinition(ModModelLayers.HUMANOID_BABY_WITCH_HAT,
                () -> HatModel.createWitchHatLayer().apply(BABY_TRANSFORMER));
        context.registerLayerDefinition(ModModelLayers.HUMANOID_SANTA_HAT, HatModel::createSantaHatLayer);
        context.registerLayerDefinition(ModModelLayers.HUMANOID_BABY_SANTA_HAT,
                () -> HatModel.createSantaHatLayer().apply(BABY_TRANSFORMER));
        context.registerArmorDefinition(ModModelLayers.ARMOR_STAND_CLOTHING, ClothingModel::createArmorLayerSet);
        context.registerArmorDefinition(ModModelLayers.ARMOR_STAND_SMALL_CLOTHING,
                () -> ClothingModel.createArmorLayerSet().map((LayerDefinition layerDefinition) -> {
                    return layerDefinition.apply(BABY_TRANSFORMER);
                }));
        context.registerArmorDefinition(ModModelLayers.HUSK_CLOTHING,
                () -> ClothingModel.createArmorLayerSet().map((LayerDefinition layerDefinition) -> {
                    return layerDefinition.apply(HUSK_TRANSFORMER);
                }));
        context.registerArmorDefinition(ModModelLayers.HUSK_BABY_CLOTHING,
                () -> ClothingModel.createArmorLayerSet().map((LayerDefinition layerDefinition) -> {
                    return layerDefinition.apply(BABY_TRANSFORMER).apply(HUSK_TRANSFORMER);
                }));
        context.registerLayerDefinition(ModModelLayers.HUSK_WITCH_HAT,
                () -> HatModel.createWitchHatLayer().apply(HUSK_TRANSFORMER));
        context.registerLayerDefinition(ModModelLayers.HUSK_BABY_WITCH_HAT,
                () -> HatModel.createWitchHatLayer().apply(BABY_TRANSFORMER).apply(HUSK_TRANSFORMER));
        context.registerLayerDefinition(ModModelLayers.HUSK_SANTA_HAT,
                () -> HatModel.createSantaHatLayer().apply(HUSK_TRANSFORMER));
        context.registerLayerDefinition(ModModelLayers.HUSK_BABY_SANTA_HAT,
                () -> HatModel.createSantaHatLayer().apply(BABY_TRANSFORMER).apply(HUSK_TRANSFORMER));
        context.registerArmorDefinition(ModModelLayers.WITHER_SKELETON_CLOTHING,
                () -> ClothingModel.createArmorLayerSet().map((LayerDefinition layerDefinition) -> {
                    return layerDefinition.apply(WITHER_SKELETON_TRANSFORMER);
                }));
        context.registerArmorDefinition(ModModelLayers.WITHER_SKELETON_BABY_CLOTHING,
                () -> ClothingModel.createArmorLayerSet().map((LayerDefinition layerDefinition) -> {
                    return layerDefinition.apply(BABY_TRANSFORMER).apply(WITHER_SKELETON_TRANSFORMER);
                }));
        context.registerLayerDefinition(ModModelLayers.WITHER_SKELETON_WITCH_HAT,
                () -> HatModel.createWitchHatLayer().apply(WITHER_SKELETON_TRANSFORMER));
        context.registerLayerDefinition(ModModelLayers.WITHER_SKELETON_BABY_WITCH_HAT,
                () -> HatModel.createWitchHatLayer()
                        .apply(BABY_TRANSFORMER)
                        .apply(WITHER_SKELETON_TRANSFORMER));
        context.registerLayerDefinition(ModModelLayers.WITHER_SKELETON_SANTA_HAT,
                () -> HatModel.createSantaHatLayer().apply(WITHER_SKELETON_TRANSFORMER));
        context.registerLayerDefinition(ModModelLayers.WITHER_SKELETON_BABY_SANTA_HAT,
                () -> HatModel.createSantaHatLayer()
                        .apply(BABY_TRANSFORMER)
                        .apply(WITHER_SKELETON_TRANSFORMER));
    }

    @Override
    public void onRegisterSkullRenderers(SkullRenderersContext context) {
        context.registerSkullRenderer(ModRegistry.VILLAGER_SKULL_TYPE,
                VillagerHeadModel.VILLAGER_LOCATION,
                (EntityModelSet entityModelSet) -> {
                    return new SkullModel(entityModelSet.bakeLayer(ModModelLayers.VILLAGER_HEAD));
                });
        context.registerSkullRenderer(ModRegistry.IRON_GOLEM_SKULL_TYPE,
                VillagerHeadModel.IRON_GOLEM_LOCATION,
                (EntityModelSet entityModelSet) -> {
                    return new SkullModel(entityModelSet.bakeLayer(ModModelLayers.IRON_GOLEM_HEAD));
                });
        context.registerSkullRenderer(ModRegistry.ILLAGER_SKULL_TYPE,
                VillagerHeadModel.PILLAGER_LOCATION,
                (EntityModelSet entityModelSet) -> {
                    return new SkullModel(entityModelSet.bakeLayer(ModModelLayers.ILLAGER_HEAD));
                });
    }

    @Override
    public void onRegisterBuiltInBlockModels(BuiltInBlockModelsContext context) {
        createMobHeads(context,
                ModRegistry.VILLAGER_SKULL_TYPE,
                ModBlocks.VILLAGER_HEAD_BLOCK.value(),
                ModBlocks.VILLAGER_WALL_HEAD_BLOCK.value());
        createMobHeads(context,
                ModRegistry.IRON_GOLEM_SKULL_TYPE,
                ModBlocks.IRON_GOLEM_HEAD_BLOCK.value(),
                ModBlocks.IRON_GOLEM_WALL_HEAD_BLOCK.value());
        createMobHeads(context,
                ModRegistry.ILLAGER_SKULL_TYPE,
                ModBlocks.ILLAGER_HEAD_BLOCK.value(),
                ModBlocks.ILLAGER_WALL_HEAD_BLOCK.value());
    }

    /**
     * @see BuiltInBlockModels#createMobHeads(BuiltInBlockModels.Builder, SkullBlock.Types, Block, Block)
     */
    public static void createMobHeads(BuiltInBlockModelsContext context, SkullBlock.Type type, Block ground, Block wall) {
        context.registerModelFactory(ground, createMobHead(type));
        context.registerModelFactory(wall, createMobWallHead(type));
    }

    /**
     * @see BuiltInBlockModels#createMobHead(SkullBlock.Types)
     */
    public static BuiltInBlockModels.SpecialModelFactory createMobHead(SkullBlock.Type type) {
        return BuiltInBlockModels.specialModelWithPropertyDispatch(SkullBlock.ROTATION, (Integer rotation) -> {
            return BuiltInBlockModels.special(new SkullSpecialRenderer.Unbaked(type),
                    SkullBlockRenderer.TRANSFORMATIONS.freeTransformations(rotation));
        });
    }

    /**
     * @see BuiltInBlockModels#createMobWallHead(SkullBlock.Types)
     */
    public static BuiltInBlockModels.SpecialModelFactory createMobWallHead(SkullBlock.Type type) {
        return BuiltInBlockModels.specialModelWithPropertyDispatch(WallSkullBlock.FACING, (Direction facing) -> {
            return BuiltInBlockModels.special(new SkullSpecialRenderer.Unbaked(type),
                    SkullBlockRenderer.TRANSFORMATIONS.wallTransformation(facing));
        });
    }
}
