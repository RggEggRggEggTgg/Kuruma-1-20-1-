package com.jdmmc.kurumamod;

import com.jdmmc.kurumamod.entity.KurumaCarEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Registry entries for the Fabric 1.20.1 port. */
public final class KurumaEntities {
    public static final EntityType<KurumaCarEntity> CAR = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            new ResourceLocation(KurumaFabricPort.MOD_ID, "car"),
            EntityType.Builder.<KurumaCarEntity>of(KurumaCarEntity::new, MobCategory.MISC)
                    .sized(2.0F, 1.2F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("kurumamod:car")
    );

    private KurumaEntities() {
    }

    public static void register() {
        // Referencing CAR triggers static registration.
    }
}
