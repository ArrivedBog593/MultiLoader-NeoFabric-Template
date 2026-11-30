package com.example.examplemod.fabric;

import com.example.examplemod.Constants;
import com.example.examplemod.client.CommonClientClass;
import net.fabricmc.api.ClientModInitializer;

// The "client" entry point in fabric.mod.json: runs after "main", and only on
// the client, never on a dedicated server, so client-only classes are safe
// here (rendering, key bindings, screens).
public class ExampleModFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Constants.LOG.info("Hello Fabric client!");
        CommonClientClass.init();
    }
}
