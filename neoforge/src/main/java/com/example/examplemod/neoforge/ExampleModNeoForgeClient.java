package com.example.examplemod.neoforge;

import com.example.examplemod.Constants;
import com.example.examplemod.client.CommonClientClass;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

// A second @Mod class for the same mod, as in the MDK: with dist = CLIENT,
// NeoForge constructs it on the client only, never on a dedicated server, so
// client-only classes are safe here (rendering, key mappings, screens).
@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class ExampleModNeoForgeClient {

    public ExampleModNeoForgeClient(IEventBus modEventBus, ModContainer modContainer) {
        Constants.LOG.info("Hello NeoForge client!");
        CommonClientClass.init();
    }
}
