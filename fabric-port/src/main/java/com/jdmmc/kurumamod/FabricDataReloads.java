package com.jdmmc.kurumamod;

import com.jdmmc.kurumamod.car.CarTypeLoader;
import com.jdmmc.kurumamod.part.CarPartLoader;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Fabric 1.20.1 adapter for Kuruma's data-pack reload listeners.
 * Only the logical server reads vehicle and part definitions; clients receive
 * the authoritative lists from the server once networking is ported.
 */
final class FabricDataReloads {
    private FabricDataReloads() {}

    static void register() {
        ResourceManagerHelper serverData = ResourceManagerHelper.get(PackType.SERVER_DATA);
        serverData.registerReloadListener(identified("cars", new CarTypeLoader()));
        serverData.registerReloadListener(identified("car_parts", new CarPartLoader()));
    }

    private static IdentifiableResourceReloadListener identified(
            String path, PreparableReloadListener delegate) {
        ResourceLocation id = new ResourceLocation(KurumaFabricPort.MOD_ID, path);
        return new IdentifiableResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return id;
            }

            @Override
            public CompletableFuture<Void> reload(PreparationBarrier barrier,
                    ResourceManager manager, ProfilerFiller prepareProfiler,
                    ProfilerFiller applyProfiler, Executor backgroundExecutor,
                    Executor gameExecutor) {
                return delegate.reload(barrier, manager, prepareProfiler,
                        applyProfiler, backgroundExecutor, gameExecutor);
            }

            @Override
            public String getName() {
                return delegate.getName();
            }
        };
    }
}
