package com.jdmmc.kurumamod.car;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.jdmmc.kurumamod.platform.McIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.LinkedHashMap;
import java.util.Map;

/** Reads server data-pack vehicle definitions from data/<namespace>/cars/*.json. */
public final class CarTypeLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();

    public CarTypeLoader() {
        super(GSON, CarTypeJson.DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> found, ResourceManager resources,
                         ProfilerFiller profiler) {
        Map<CarId, JsonElement> byId = new LinkedHashMap<>();
        found.forEach((id, json) -> byId.put(McIds.of(id), json));
        CarTypeJson.apply(byId);
    }
}
