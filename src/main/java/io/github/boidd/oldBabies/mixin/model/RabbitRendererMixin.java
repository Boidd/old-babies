package io.github.boidd.oldBabies.mixin.model;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.boidd.oldBabies.LayerDefinitionOverrides;
import io.github.boidd.oldBabies.OldBabies;
import io.github.boidd.oldBabies.config.Options;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RabbitRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RabbitRenderer.class)
public class RabbitRendererMixin {

    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;bakeLayer(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;", ordinal = 0))
    private static ModelPart redirectAdultBakeLayer(EntityRendererProvider.Context instance, ModelLayerLocation id) {
        if (OldBabies.getConfig().isOptionEnabled(Options.USE_OLD_ADULT_RABBITS)) {
            return LayerDefinitionOverrides.getOldLayerDefinition(id).bakeRoot();
        }
        return instance.bakeLayer(id);
    }

    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRendererProvider$Context;bakeLayer(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;", ordinal = 1))
    private static ModelPart redirectBabyBakeLayer(EntityRendererProvider.Context instance, ModelLayerLocation id) {
        if (OldBabies.getConfig().isOptionEnabled(Options.USE_OLD_BABY_RABBITS)) {
            return LayerDefinitionOverrides.getOldLayerDefinition(id).bakeRoot();
        }
        return instance.bakeLayer(id);
    }

    @ModifyReturnValue(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/RabbitRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("RETURN"))
    private Identifier modifyTextureLocation(Identifier original) {
        boolean baby = original.getPath().contains("_baby");
        boolean shouldSwap = (OldBabies.getConfig().isOptionEnabled(Options.USE_OLD_ADULT_RABBITS) && !baby) || (OldBabies.getConfig().isOptionEnabled(Options.USE_OLD_BABY_RABBITS) && baby);
        if (shouldSwap) {
            boolean resourcePackCompat = OldBabies.getConfig().isOptionEnabled(Options.RABBIT_RESOURCE_PACK_COMPATIBILITY);
            String namespace = resourcePackCompat ? original.getNamespace() : OldBabies.MOD_ID;
            String path = fixTexturePath(original, resourcePackCompat);
            return Identifier.fromNamespaceAndPath(namespace, path);
        }
        return original;
    }

    @Unique
    private String fixTexturePath(Identifier originalIdentifier, boolean resourcePackCompat) {
        Identifier withoutBaby = OldBabies.removeBabyFromIdentifier(originalIdentifier);
        String path = withoutBaby.getPath();
        if (resourcePackCompat) path = path.replace("rabbit_", "");
        return path;
    }

}
