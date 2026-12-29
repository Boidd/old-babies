package io.github.boidd.oldBabies.model;

import io.github.boidd.oldBabies.OldBabies;
import io.github.boidd.oldBabies.config.Config;
import io.github.boidd.oldBabies.config.Options;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.armadillo.AdultArmadilloModel;
import net.minecraft.client.model.animal.armadillo.BabyArmadilloModel;
import net.minecraft.client.model.animal.axolotl.AdultAxolotlModel;
import net.minecraft.client.model.animal.axolotl.BabyAxolotlModel;
import net.minecraft.client.model.animal.bee.AdultBeeModel;
import net.minecraft.client.model.animal.bee.BabyBeeModel;
import net.minecraft.client.model.animal.camel.AdultCamelModel;
import net.minecraft.client.model.animal.camel.BabyCamelModel;
import net.minecraft.client.model.animal.equine.BabyDonkeyModel;
import net.minecraft.client.model.animal.equine.BabyHorseModel;
import net.minecraft.client.model.animal.equine.DonkeyModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.animal.feline.AdultCatModel;
import net.minecraft.client.model.animal.feline.AdultOcelotModel;
import net.minecraft.client.model.animal.feline.BabyCatModel;
import net.minecraft.client.model.animal.feline.BabyOcelotModel;
import net.minecraft.client.model.animal.fox.AdultFoxModel;
import net.minecraft.client.model.animal.fox.BabyFoxModel;
import net.minecraft.client.model.animal.goat.BabyGoatModel;
import net.minecraft.client.model.animal.goat.GoatModel;
import net.minecraft.client.model.animal.llama.BabyLlamaModel;
import net.minecraft.client.model.animal.llama.LlamaModel;
import net.minecraft.client.model.animal.panda.BabyPandaModel;
import net.minecraft.client.model.animal.panda.PandaModel;
import net.minecraft.client.model.animal.polarbear.BabyPolarBearModel;
import net.minecraft.client.model.animal.polarbear.PolarBearModel;
import net.minecraft.client.model.animal.rabbit.AdultRabbitModel;
import net.minecraft.client.model.animal.rabbit.BabyRabbitModel;
import net.minecraft.client.model.animal.sniffer.SnifferModel;
import net.minecraft.client.model.animal.sniffer.SniffletModel;
import net.minecraft.client.model.animal.wolf.AdultWolfModel;
import net.minecraft.client.model.animal.wolf.BabyWolfModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.hoglin.BabyHoglinModel;
import net.minecraft.client.model.monster.hoglin.HoglinModel;
import net.minecraft.client.model.monster.piglin.*;
import net.minecraft.client.model.monster.slime.SmallSulfurCubeModel;
import net.minecraft.client.model.monster.slime.SulfurCubeModel;
import net.minecraft.client.model.monster.strider.AdultStriderModel;
import net.minecraft.client.model.monster.strider.BabyStriderModel;
import net.minecraft.client.model.monster.zombie.*;
import net.minecraft.client.model.npc.BabyVillagerModel;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

import java.lang.reflect.Constructor;
import java.util.*;
import java.util.function.Supplier;

public class ModelSwappers {

    private static final Map<EntityType<?>, Config.Category> swappableBabies = new LinkedHashMap<>();

    private record Swapper(Class<?> originalModel, Class<?> newModel, ModelLayerLocation modelLayer, Supplier<Boolean> useCondition, boolean isBaby) {

        private static Supplier<Boolean> entityTypeUseCondition(EntityType<?> entityType) {
            return () -> OldBabies.getConfig().isEntityEnabled(entityType);
        }

        private Swapper(Class<?> originalModel, Class<?> newModel, ModelLayerLocation modelLayer, EntityType<?> configKey, Config.Category configCategory) {
            this(originalModel, newModel, modelLayer, entityTypeUseCondition(configKey), true);
            swappableBabies.put(configKey, configCategory);
        }

        private Swapper(Class<?> originalModel, Class<?> newModel, ModelLayerLocation modelLayer, EntityType<?> configKey) {
            this(originalModel, newModel, modelLayer, configKey, Config.Category.OLD);
        }

        @SuppressWarnings("unchecked")
        private <M extends EntityModel<?>> Optional<M> apply(EntityRendererProvider.Context context, Class<M> inputModel, boolean baby) {
            try {
                if (originalModel.equals(inputModel) && baby == isBaby() && useCondition.get()) {
                    List<Constructor<M>> constructors = Arrays.stream((Constructor<M>[]) newModel.getConstructors()).toList();
                    if (!constructors.isEmpty()) {
                        for (Constructor<?> constructor : constructors) {
                            try {
                                M model = (M) constructor.newInstance(context.bakeLayer(modelLayer));
                                return Optional.of(model);
                            } catch (Exception exception) {
                                OldBabies.LOGGER.error(exception.toString());
                            }
                        }
                    }
                }
            } catch (Exception exception) {
                sendErrorMessage(inputModel, exception);
            }
            return Optional.empty();
        }

    }

    private static final List<Swapper> MODEL_SWAPPERS = new ArrayList<>(){{
        add(new Swapper(BabyAxolotlModel.class, AdultAxolotlModel.class, ModelLayers.AXOLOTL_BABY, EntityTypes.AXOLOTL));
        add(new Swapper(BabyBeeModel.class, AdultBeeModel.class, ModelLayers.BEE_BABY, EntityTypes.BEE));
        add(new Swapper(BabyFoxModel.class, AdultFoxModel.class, ModelLayers.FOX_BABY, EntityTypes.FOX));
        add(new Swapper(BabyGoatModel.class, GoatModel.class, ModelLayers.GOAT_BABY, EntityTypes.GOAT));
        add(new Swapper(BabyCatModel.class, AdultCatModel.class, ModelLayers.CAT_BABY, EntityTypes.CAT));
        add(new Swapper(BabyOcelotModel.class, AdultOcelotModel.class, ModelLayers.OCELOT_BABY, EntityTypes.OCELOT));
        add(new Swapper(BabyWolfModel.class, AdultWolfModel.class, ModelLayers.WOLF_BABY, EntityTypes.WOLF));
        add(new Swapper(BabyArmadilloModel.class, AdultArmadilloModel.class, ModelLayers.ARMADILLO_BABY, EntityTypes.ARMADILLO));
        add(new Swapper(BabyCamelModel.class, AdultCamelModel.class, ModelLayers.CAMEL_BABY, EntityTypes.CAMEL));
        add(new Swapper(BabyPolarBearModel.class, PolarBearModel.class, ModelLayers.POLAR_BEAR_BABY, EntityTypes.POLAR_BEAR));
        add(new Swapper(BabyLlamaModel.class, LlamaModel.class, ModelLayers.LLAMA_BABY, EntityTypes.LLAMA));
        add(new Swapper(BabyHorseModel.class, HorseModel.class, ModelLayers.HORSE_BABY, EntityTypes.HORSE));
        add(new Swapper(BabyPiglinModel.class, AdultPiglinModel.class, ModelLayers.PIGLIN_BABY, EntityTypes.PIGLIN));
        add(new Swapper(BabyZombifiedPiglinModel.class, AdultZombifiedPiglinModel.class, ModelLayers.ZOMBIFIED_PIGLIN_BABY, EntityTypes.ZOMBIFIED_PIGLIN));
        add(new Swapper(BabyVillagerModel.class, VillagerModel.class, ModelLayers.VILLAGER_BABY, EntityTypes.VILLAGER));
        add(new Swapper(BabyZombieModel.class, ZombieModel.class, ModelLayers.ZOMBIE_BABY, EntityTypes.ZOMBIE));
        add(new Swapper(BabyZombieVillagerModel.class, ZombieVillagerModel.class, ModelLayers.ZOMBIE_VILLAGER_BABY, EntityTypes.VILLAGER));
        add(new Swapper(BabyDrownedModel.class, DrownedModel.class, ModelLayers.DROWNED_BABY, EntityTypes.DROWNED));
        add(new Swapper(BabyDonkeyModel.class, DonkeyModel.class, ModelLayers.DONKEY_BABY, EntityTypes.DONKEY));
        add(new Swapper(BabyHoglinModel.class, HoglinModel.class, ModelLayers.HOGLIN_BABY, EntityTypes.HOGLIN));
        add(new Swapper(BabyPandaModel.class, PandaModel.class, ModelLayers.PANDA_BABY, EntityTypes.PANDA));
        add(new Swapper(SniffletModel.class, SnifferModel.class, ModelLayers.SNIFFER_BABY, EntityTypes.SNIFFER));
        add(new Swapper(BabyStriderModel.class, AdultStriderModel.class, ModelLayers.STRIDER_BABY, EntityTypes.STRIDER));

        add(new Swapper(BabyFrostbiteModel.class, FrostbiteModel.class, ModelLayers.FROSTBITE_BABY, EntityTypes.FROSTBITE, Config.Category.NEW));
        add(new Swapper(SmallSulfurCubeModel.class, SulfurCubeModel.class, ModelLayers.SULFUR_CUBE_SMALL, EntityTypes.SULFUR_CUBE, Config.Category.NEW));

        add(new Swapper(AdultRabbitModel.class, ClassicRabbitModel.class, ModelLayers.RABBIT, () -> OldBabies.getConfig().isOptionEnabled(Options.USE_OLD_ADULT_RABBITS), false));
        add(new Swapper(BabyRabbitModel.class, ClassicRabbitModel.class, ModelLayers.RABBIT_BABY, () -> OldBabies.getConfig().isOptionEnabled(Options.USE_OLD_BABY_RABBITS), true));
    }};

    public static List<EntityType<?>> getSwapperTypes(Config.Category targetCategory) {
        List<EntityType<?>> list = new ArrayList<>();
        for (EntityType<?> type : swappableBabies.keySet()) {
            if (swappableBabies.get(type) == targetCategory) list.add(type);
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    public static Optional<EntityModel<?>> tryReplaceEntityModel(EntityRendererProvider.Context context, Class<? extends EntityModel<?>> inputModel, boolean baby) {
        for (Swapper swapper : MODEL_SWAPPERS) {
            try {
                Optional<EntityModel<?>> model = (Optional<EntityModel<?>>) swapper.apply(context, inputModel, baby);
                if (model.isPresent()) {
                    return model;
                }
            } catch (Exception exception) {
                sendErrorMessage(inputModel, exception);
            }
        }
        return Optional.empty();
    }

    private static void sendErrorMessage(Class<?> inputClass, Exception exception) {
        OldBabies.LOGGER.warn("Error trying to create swapped entity model for {}: {}", inputClass.getName(), exception.getMessage());
    }

}
