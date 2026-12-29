package io.github.boidd.oldBabies.neoforge;

import io.github.boidd.oldBabies.OldBabies;
import io.github.boidd.oldBabies.config.ConfigScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.nio.file.Path;

@Mod(value= OldBabies.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = OldBabies.MOD_ID, value = Dist.CLIENT)
public class OldBabiesNeoForge {

    public OldBabiesNeoForge(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (_, screen) -> new ConfigScreen(screen));
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        OldBabies.initialize(Path.of(FMLConfig.defaultConfigPath()), true);
    }

}
