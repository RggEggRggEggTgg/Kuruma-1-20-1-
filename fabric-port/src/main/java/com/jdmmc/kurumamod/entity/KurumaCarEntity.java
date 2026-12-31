package com.jdmmc.kurumamod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Registered Fabric 1.20.1 Kuruma vehicle entity.
 *
 * <p>This first entity slice establishes the real Minecraft entity lifecycle
 * and persistence. Driving physics, seats, synchronized vehicle state, and
 * custom rendering are intentionally not faked; they are the next integration
 * layers before this entity is driveable.</p>
 */
public final class KurumaCarEntity extends Entity {
    public KurumaCarEntity(EntityType<? extends KurumaCarEntity> type, Level level) {
        super(type, level);
        this.noPhysics = false;
    }

    @Override
    protected void defineSynchedData() {
        // Vehicle synchronization fields will be registered alongside the
        // Fabric packet/state adapter.
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        // Persistent vehicle spec and fitment are added with the data adapter.
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        // Persistent vehicle spec and fitment are added with the data adapter.
    }

    @Override
    public void tick() {
        super.tick();
        // Entity lifecycle is active. CarCore physics is wired after the
        // complete CarHost block/collision adapter is available.
    }
}
