package com.jdmmc.kurumamod.platform;

import com.jdmmc.kurumamod.car.CarId;
import net.minecraft.resources.ResourceLocation;

/** Converts the shared core identifier to and from Minecraft's 1.20.1 identifier. */
public final class McIds {
    private McIds() {}

    public static ResourceLocation mc(CarId id) {
        return id == null ? null : new ResourceLocation(id.namespace(), id.path());
    }

    public static CarId of(ResourceLocation id) {
        return id == null ? null : CarId.of(id.getNamespace(), id.getPath());
    }
}
