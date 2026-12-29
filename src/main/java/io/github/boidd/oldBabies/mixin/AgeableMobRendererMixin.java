package io.github.boidd.oldBabies.mixin;

import io.github.boidd.oldBabies.model.ModelSwappers;
import io.github.boidd.oldBabies.OldBabies;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@SuppressWarnings("deprecation")
@Mixin(AgeableMobRenderer.class)
public abstract class AgeableMobRendererMixin<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends MobRenderer<T, S, M> {

    @Shadow
    public M babyModel;

    @Shadow @Final @Mutable
    private M adultModel;

    public AgeableMobRendererMixin(EntityRendererProvider.Context context, M model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void overrideBabyModels(EntityRendererProvider.Context context, EntityModel<S> adultModel, EntityModel<S> babyModel, float shadow, CallbackInfo ci) {
        this.adultModel = replaceModel(context, adultModel, false);
        this.babyModel = replaceModel(context, babyModel, true);
    }

    @Unique
    @SuppressWarnings("unchecked")
    private M replaceModel(EntityRendererProvider.Context context, EntityModel<S> originalModel, boolean baby) {
        try {
            Optional<EntityModel<?>> possibleReplacement = ModelSwappers.tryReplaceEntityModel(context, (Class<? extends EntityModel<?>>) originalModel.getClass(), baby);
            if (possibleReplacement.isPresent()) {
                EntityModel<?> replacementModel = possibleReplacement.get();
                OldBabies.LOGGER.debug("Successfully swapped model {} for {}", babyModel.getClass().getName(), replacementModel.getClass().getName());
                return (M) replacementModel;
            }
        } catch (Exception exception) {
            OldBabies.LOGGER.error("Failed to swap the model {}: {}", babyModel.getClass().getName(), exception.getMessage());
        }
        return (M) originalModel;
    }

}
