package io.github.boidd.oldBabies.mixin.model.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.boidd.oldBabies.Constants;
import io.github.boidd.oldBabies.OldBabies;
import io.github.boidd.oldBabies.config.Config;
import io.github.boidd.oldBabies.config.Options;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMixin {

    @Inject(method = "useBabyOffset", at = @At("HEAD"), cancellable = true)
    private <S extends ArmedEntityRenderState> void beforeUseBabyOffset(S state, CallbackInfoReturnable<Boolean> cir) {
        Config config = OldBabies.getConfig();
        if (config.isEntityEnabled(OldBabies.getConfigType(state.entityType)) && config.isOptionEnabled(Options.SHRINK_HELD_ITEMS)) cir.setReturnValue(false);
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ArmedModel;translateToHand(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V", shift = At.Shift.AFTER))
    private <S extends ArmedEntityRenderState> void afterScaleAndTranslate(S state, ItemStackRenderState item, ItemStack itemStack, HumanoidArm arm, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci) {
        Config config = OldBabies.getConfig();
        if (state.isBaby && !config.isOptionEnabled(Options.SHRINK_HELD_ITEMS) && config.isEntityEnabled(state.entityType)) {
            float scale = Constants.HUMANOID_BABY_SCALE;
            poseStack.scale(scale, scale, scale);
        }
    }

}
