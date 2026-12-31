package com.jdmmc.kurumamod.platform;

import com.jdmmc.kurumamod.physics.BlockField;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Objects;

/**
 * Collects real Minecraft block collision shapes for Kuruma's physics core.
 * The returned BlockField contains world-space boxes and treats the world
 * border as a solid wall, matching the core's collision-query contract.
 */
public final class FabricBlockFieldCollector {
    private static final double PROBE_EPSILON = 1.0e-5;

    private final Entity entity;
    private final Level level;

    public FabricBlockFieldCollector(Entity entity) {
        this.entity = Objects.requireNonNull(entity, "entity");
        this.level = entity.level();
    }

    public void collect(BlockField field, double[] area, double centerX, double centerZ) {
        Objects.requireNonNull(field, "field");
        if (area == null || area.length != 6) {
            throw new IllegalArgumentException("Area must be {minX,minY,minZ,maxX,maxY,maxZ}");
        }
        field.clear();
        AABB bounds = new AABB(area[0], area[1], area[2], area[3], area[4], area[5]);

        for (VoxelShape shape : level.getBlockCollisions(entity, bounds)) {
            for (AABB box : shape.toAabbs()) {
                field.add(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
            }
        }

        double[] border = borderFor(centerX, centerZ);
        if (border != null) {
            field.addBorderWalls(area, border);
        }
        field.setOutside(area.clone(), this::solidAt);
    }

    private double[] borderFor(double x, double z) {
        net.minecraft.world.level.border.WorldBorder border = level.getWorldBorder();
        if (!border.isWithinBounds(x, z)) {
            return null;
        }
        return new double[]{border.getMinX(), border.getMinZ(), border.getMaxX(), border.getMaxZ()};
    }

    private boolean solidAt(double x, double y, double z) {
        if (BlockField.outsideBorder(currentBorder(), x, z)) {
            return true;
        }
        AABB probe = new AABB(
                x - PROBE_EPSILON, y - PROBE_EPSILON, z - PROBE_EPSILON,
                x + PROBE_EPSILON, y + PROBE_EPSILON, z + PROBE_EPSILON
        );
        return level.getBlockCollisions(entity, probe).iterator().hasNext();
    }

    private double[] currentBorder() {
        net.minecraft.world.level.border.WorldBorder border = level.getWorldBorder();
        if (!border.isWithinBounds(entity.position().x, entity.position().z)) {
            return null;
        }
        return new double[]{border.getMinX(), border.getMinZ(), border.getMaxX(), border.getMaxZ()};
    }
}
