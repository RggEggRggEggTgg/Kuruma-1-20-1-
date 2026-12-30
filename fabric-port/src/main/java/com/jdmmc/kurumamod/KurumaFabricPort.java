package com.jdmmc.kurumamod;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Initial Fabric 1.20.1 entry point for the Kuruma port.
 *
 * PORT STATUS: this is only the loader/build scaffold. The upstream physics
 * core is compiled into the build, but vehicle entities, rendering, controls,
 * networking, data loading, and gameplay hooks still need to be ported.
 */
public final class KurumaFabricPort implements ModInitializer {
    public static final String MOD_ID = "kurumamod";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Kuruma Fabric 1.20.1 port scaffold loaded. Vehicle gameplay port is not complete yet.");
    }
}
