package com.jdmmc.kurumamod.platform;

import com.jdmmc.kurumamod.car.CarHost;
import com.jdmmc.kurumamod.car.CarSync;
import com.jdmmc.kurumamod.ground.GroundSensor;
import com.jdmmc.kurumamod.physics.BlockField;
import com.jdmmc.kurumamod.physics.CarHull;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Objects;

/**
 * Shared Minecraft 1.20.1 bridge for the Kuruma simulation host.
 *
 * <p>This class deliberately supplies only the operations that can be mapped
 * safely to vanilla Entity/Level APIs. The concrete car entity must still own
 * simulation authority, synchronized state, block collection, vehicle-to-vehicle
 * movement, and impact effects; those are left abstract rather than silently
 * replaced with non-physical placeholder behavior.</p>
 */
public abstract class FabricCarHostBridge implements CarHost {
    protected final Entity vehicle;
    protected final Level level;
    private final GroundSensor.World groundWorld;
    private final FabricBlockFieldCollector blockCollector;

    protected FabricCarHostBridge(Entity vehicle, GroundSensor.World groundWorld) {
        this.vehicle = Objects.requireNonNull(vehicle, "vehicle");
        this.level = vehicle.level();
        this.groundWorld = Objects.requireNonNull(groundWorld, "groundWorld");
        this.blockCollector = new FabricBlockFieldCollector(vehicle);
        if (groundWorld == this) {
            throw new IllegalArgumentException("A car host cannot delegate ground queries to itself");
        }
    }

    @Override
    public final boolean clientSide() {
        return level.isClientSide;
    }

    @Override
    public final float vanillaYaw() {
        return vehicle.getYRot();
    }

    @Override
    public final void setVanillaYaw(float yaw) {
        vehicle.setYRot(yaw);
    }

    @Override
    public final void wrapVanillaRotation() {
        vehicle.setRot(vehicle.getYRot(), vehicle.getXRot());
    }

    @Override
    public final double posX() {
        return vehicle.getX();
    }

    @Override
    public final double posY() {
        return vehicle.getY();
    }

    @Override
    public final double posZ() {
        return vehicle.getZ();
    }

    @Override
    public final void placeAt(double x, double y, double z) {
        vehicle.setPos(x, y, z);
    }

    @Override
    public final GroundSensor.Hit castDown(double x, double fromY, double toY, double z) {
        return groundWorld.castDown(x, fromY, toY, z);
    }

    @Override
    public final double solidTopAbove(double x, double y, double z) {
        return groundWorld.solidTopAbove(x, y, z);
    }

    @Override
    public final double[] tireGroundEdges() {
        return groundWorld.tireGroundEdges();
    }

    @Override
    public final boolean recordsTrace() {
        return groundWorld.recordsTrace();
    }

    // Deliberately abstract: these require the actual vehicle entity and its
    // networking/collision lifecycle, not a generic Entity wrapper.
    @Override public abstract boolean simulatedOnThisClient();
    @Override public abstract boolean simulatedHere();
    @Override public abstract CarSync synced();
    @Override public final boolean rainingHere() { return level.isRainingAt(vehicle.blockPosition()); }
    @Override public final void collectBlocks(BlockField field, double[] area, double x, double z) {
        blockCollector.collect(field, area, x, z);
    }
    @Override public abstract Move moveWithCars(double dx, double dy, double dz);
    @Override public abstract com.jdmmc.kurumamod.car.CarCore carCore();
    @Override public abstract void pushCar(CarHost other, float dx, float dz, float dYawRate);
    @Override public abstract void setCollisions(boolean horizontal, boolean vertical);
    @Override public abstract void reportImpact(double impact);
    @Override public abstract void reportScrape(float[] offset, float[] normal, float[] velocity, float impact);
}
