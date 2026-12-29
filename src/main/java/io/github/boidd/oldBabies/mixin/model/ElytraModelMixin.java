package io.github.boidd.oldBabies.mixin.model;

import io.github.boidd.oldBabies.OldBabies;
import io.github.boidd.oldBabies.config.Config;
import io.github.boidd.oldBabies.config.Options;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.equipment.ElytraModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ElytraModel.class)
public abstract class ElytraModelMixin extends EntityModel<HumanoidRenderState> {

    protected ElytraModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Ljava/lang/Object;)V", shift = At.Shift.AFTER))
    private void beginSetupAnim(HumanoidRenderState state, CallbackInfo ci) {
        Config config = OldBabies.getConfig();
        if (state.isBaby && config.isOptionEnabled(Options.FIX_ELYTRAS)) {
            this.root.z -= 1f;
            if (!config.isEntityEnabled(state.entityType)) {
                this.root.z -= 0.5f;
                this.root.y += 2.5f;
            }
        }
    }

}
