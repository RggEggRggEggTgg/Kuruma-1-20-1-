package com.jdmmc.kurumamod.ground;

import com.jdmmc.kurumamod.surface.RoadSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Objects;

/**
 * Minecraft 1.20.1 world adapter for Kuruma's game-independent ground sensor.
 *
 * <p>This is deliberately limited to ground queries. It does not pretend to be
 * the complete CarHost: vehicle collision collection, movement authority, and
 * entity synchronization are implemented by the vehicle entity adapter.</p>
 */
public final class FabricGroundWorld implements GroundSensor.World {
    private static final double EDGE_EPSILON = 1.0e-7;

    private final Level level;
    private final double[] tireEdges;
    private final boolean recordTrace;

    public FabricGroundWorld(Level level, double innerTireEdge, double outerTireEdge,
                             boolean recordTrace) {
        this.level = Objects.requireNonNull(level, "level");
        if (!Double.isFinite(innerTireEdge) || !Double.isFinite(outerTireEdge)
                || innerTireEdge < 0.0 || outerTireEdge < innerTireEdge) {
            throw new IllegalArgumentException("Tire ground edges must be finite, non-negative, and ordered");
        }
        this.tireEdges = new double[]{innerTireEdge, outerTireEdge};
        this.recordTrace = recordTrace;
    }

    @Override
    public GroundSensor.Hit castDown(double x, double fromY, double toY, double z) {
        BlockHitResult result = level.clip(new ClipContext(
                new Vec3(x, fromY, z),
                new Vec3(x, toY, z),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                null
        ));
        return new FabricHit(result);
    }

    @Override
    public double solidTopAbove(double x, double y, double z) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
            return Double.NEGATIVE_INFINITY;
        }

        int blockX = BlockPos.containing(x, y, z).getX();
        int blockZ = BlockPos.containing(x, y, z).getZ();
        int firstY = BlockPos.containing(x, y, z).getY();
        double localX = x - blockX;
        double localZ = z - blockZ;
        double top = Double.NEGATIVE_INFINITY;

        // Find a collision-shape interval containing the queried point.
        for (int blockY = firstY; blockY < level.getMaxBuildHeight(); blockY++) {
            List<net.minecraft.world.phys.AABB> boxes = collisionBoxes(blockX, blockY, blockZ);
            for (net.minecraft.world.phys.AABB box : boxes) {
                if (localX >= box.minX - EDGE_EPSILON && localX <= box.maxX + EDGE_EPSILON
                        && localZ >= box.minZ - EDGE_EPSILON && localZ <= box.maxZ + EDGE_EPSILON) {
                    double bottom = blockY + box.minY;
                    double candidateTop = blockY + box.maxY;
                    if (bottom <= y + EDGE_EPSILON && candidateTop >= y - EDGE_EPSILON) {
                        top = Math.max(top, candidateTop);
                    }
                }
            }
            if (top != Double.NEGATIVE_INFINITY) {
                break;
            }
        }
        if (top == Double.NEGATIVE_INFINITY) {
            return top;
        }

        // Continue through collision boxes that touch the current top, as the
        // core expects one uninterrupted solid column rather than a single block.
        int nextBlockY = (int) Math.floor(top);\n        if (top - nextBlockY > EDGE_EPSILON) {\n            nextBlockY++;\n        }\n        for (int blockY = nextBlockY; blockY < level.getMaxBuildHeight(); blockY++) {
            double extendedTop = top;
            for (net.minecraft.world.phys.AABB box : collisionBoxes(blockX, blockY, blockZ)) {
                if (localX >= box.minX - EDGE_EPSILON && localX <= box.maxX + EDGE_EPSILON
                        && localZ >= box.minZ - EDGE_EPSILON && localZ <= box.maxZ + EDGE_EPSILON) {
                    double bottom = blockY + box.minY;
                    double candidateTop = blockY + box.maxY;
                    if (bottom <= top + EDGE_EPSILON && candidateTop > extendedTop) {
                        extendedTop = candidateTop;
                    }
                }
            }
            if (extendedTop <= top + EDGE_EPSILON) {
                break;
            }
            top = extendedTop;
        }
        return top;
    }

    private List<net.minecraft.world.phys.AABB> collisionBoxes(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
        return shape.toAabbs();
    }

    @Override
    public double[] tireGroundEdges() {
        return tireEdges.clone();
    }

    @Override
    public boolean recordsTrace() {
        return recordTrace;
    }

    private static final class FabricHit implements GroundSensor.Hit {
        private final BlockHitResult result;

        private FabricHit(BlockHitResult result) {
            this.result = result;
        }

        @Override
        public boolean miss() {
            return result.getType() == HitResult.Type.MISS;
        }

        @Override
        public boolean inside() {
            return result.isInside();
        }

        @Override
        public double x() {
            return result.getLocation().x;
        }

        @Override
        public double y() {
            return result.getLocation().y;
        }

        @Override
        public double z() {
            return result.getLocation().z;
        }

        @Override
        public RoadSurface surface() {
            // Surface-tag conversion is the next part of the platform bridge.
            // PAVED is the core's documented fallback for unclassified blocks.
            return RoadSurface.PAVED;
        }
    }
}
