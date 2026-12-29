package io.github.boidd.oldBabies.fabric;

import io.github.boidd.oldBabies.OldBabies;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class OldBabiesFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricLoader loader = FabricLoader.getInstance();
        boolean modMenuLoaded = loader.isModLoaded("modmenu");
        OldBabies.initialize(loader.getConfigDir(), modMenuLoaded);

    }
}
