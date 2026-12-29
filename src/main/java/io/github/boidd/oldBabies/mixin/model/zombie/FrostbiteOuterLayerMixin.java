package io.github.boidd.oldBabies.mixin.model.zombie;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.boidd.oldBabies.Constants;
import io.github.boidd.oldBabies.OldBabies;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.monster.zombie.FrostbiteModel;
import net.minecraft.client.model.monster.zombie.ZombieModel;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.FrostbiteOuterLayer;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.world.entity.EntityTypes;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FrostbiteOuterLayer.class)
public class FrostbiteOuterLayerMixin {

    @Unique
    private FrostbiteModel oldBabyModel;
    @Unique
    private boolean shouldUseOldBabyModel = false;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void afterInit(RenderLayerParent<ZombieRenderState, ZombieModel<ZombieRenderState>> renderer, EntityModelSet modelSet, CallbackInfo ci) {
        this.oldBabyModel = new FrostbiteModel(modelSet.bakeLayer(Constants.FROSTBITE_BABY_OUTER_LAYER));
    }

    @ModifyExpressionValue(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ZombieRenderState;FF)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/ZombieRenderState;isBaby:Z", opcode = Opcodes.GETFIELD))
    private boolean modifyShouldRenderOuterLayer(boolean original) {
        boolean isOldModelEnabled = OldBabies.getConfig().isEntityEnabled(EntityTypes.FROSTBITE);
        shouldUseOldBabyModel = original && isOldModelEnabled;
        return original && !isOldModelEnabled;
    }

    @ModifyArg(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/ZombieRenderState;FF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/layers/FrostbiteOuterLayer;coloredCutoutModelCopyLayerRender(Lnet/minecraft/client/model/Model;Lnet/minecraft/resources/Identifier;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;II)V"))
    private Model<?> modifyModel(Model<?> model) {
        if (shouldUseOldBabyModel) return this.oldBabyModel;
        return model;
    }

}
