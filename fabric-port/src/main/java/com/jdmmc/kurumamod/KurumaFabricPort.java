package com.jdmmc.kurumamod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric 1.20.1 entry point. The data-pack loading slice is now wired;
 * vehicle entity, item, rendering, controls, and networking are still being ported.
 */
public final class KurumaFabricPort implements ModInitializer {
    public static final String MOD_ID = "kurumamod";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        KurumaEntities.register();
        FabricDataReloads.register();
        LOGGER.info("Kuruma Fabric 1.20.1: registered the car entity and server data-pack loaders.");
    }
}
