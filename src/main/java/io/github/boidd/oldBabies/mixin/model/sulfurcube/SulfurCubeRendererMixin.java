package io.github.boidd.oldBabies.mixin.model.sulfurcube;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.boidd.oldBabies.OldBabies;
import net.minecraft.client.renderer.entity.SulfurCubeRenderer;
import net.minecraft.client.renderer.entity.state.SulfurCubeRenderState;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SulfurCubeRenderer.class)
public class SulfurCubeRendererMixin {

    @WrapMethod(method = "scale(Lnet/minecraft/client/renderer/entity/state/SulfurCubeRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V")
    private void wrapScaleMethod(SulfurCubeRenderState state, PoseStack poseStack, Operation<Void> original) {
        boolean modifyBaby = state.isBaby && OldBabies.getConfig().isEntityEnabled(EntityTypes.SULFUR_CUBE);
        if (modifyBaby) state.isBaby = false;
        original.call(state, poseStack);
        if (modifyBaby) state.isBaby = true;
    }

}
