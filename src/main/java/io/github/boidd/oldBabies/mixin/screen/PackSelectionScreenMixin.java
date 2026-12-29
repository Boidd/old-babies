package io.github.boidd.oldBabies.mixin.screen;

import io.github.boidd.oldBabies.OldBabies;
import io.github.boidd.oldBabies.config.ConfigScreen;
import io.github.boidd.oldBabies.config.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.nio.file.Path;

@Mixin(PackSelectionScreen.class)
public abstract class PackSelectionScreenMixin extends Screen {

    @Shadow @Final
    private Path packDir;

    protected PackSelectionScreenMixin(Component title) {
        super(title);
    }

    @Redirect(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;", ordinal = 4))
    private <T extends LayoutElement> T insertConfigButton(LinearLayout instance, T child) {
        boolean isResourcePackScreen = this.packDir.equals(minecraft.getResourcePackDirectory());
        if (isResourcePackScreen && !OldBabies.getConfig().isOptionEnabled(Options.HIDE_BUTTON)) {
            Button button = Button.builder(Component.literal("Old Babies"), _ -> minecraft.gui.setScreen((new ConfigScreen(this)))).build();
            instance.addChild(button);
        }
        return instance.addChild(child);
    }

}
