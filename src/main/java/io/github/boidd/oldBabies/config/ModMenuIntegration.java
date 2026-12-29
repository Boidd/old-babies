package io.github.boidd.oldBabies.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.NonNull;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public @NonNull ConfigScreenFactory<?> getModConfigScreenFactory() {
        return (ConfigScreenFactory<Screen>) ConfigScreen::new;
    }

}
