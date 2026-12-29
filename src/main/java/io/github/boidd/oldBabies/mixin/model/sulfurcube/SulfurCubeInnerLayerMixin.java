package io.github.boidd.oldBabies.mixin.model.sulfurcube;

import io.github.boidd.oldBabies.OldBabies;
import net.minecraft.client.renderer.entity.layers.SulfurCubeInnerLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SulfurCubeInnerLayer.class)
public class SulfurCubeInnerLayerMixin {

    @ModifyArg(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SulfurCubeRenderState;FF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;entityTranslucent(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;", ordinal = 0))
    private Identifier removeBabyFromIdentifierIfNecessary(Identifier orig) {
        return OldBabies.removeBabyFromIdentifier(orig, EntityTypes.SULFUR_CUBE);
    }

}
