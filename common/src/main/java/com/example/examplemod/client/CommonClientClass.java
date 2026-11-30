package com.example.examplemod.client;

import com.example.examplemod.Constants;

// The client half of CommonClass, called from each loader's client entry
// point only: code here may use client-only classes (Minecraft, screens,
// renderers, key mappings), which do not exist on a dedicated server. Keep
// them out of CommonClass and of anything else a server loads.
public final class CommonClientClass {

    private CommonClientClass() {
    }

    public static void init() {
        Constants.LOG.info("Hello from common client init!");
    }
}
