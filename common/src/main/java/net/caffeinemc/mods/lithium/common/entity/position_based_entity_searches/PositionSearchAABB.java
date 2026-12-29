package net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Marker AABB for Position Entity Searches
 */
final public class PositionSearchAABB extends AABB {
    public PositionSearchAABB(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        super(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public PositionSearchAABB(final BlockPos pos) {
        super(pos);
    }

    public PositionSearchAABB(final Vec3 begin, final Vec3 end) {
        super(begin, end);
    }

    public boolean containsInclusive(final Vec3 vec) {
        return this.containsInclusive(vec.x, vec.y, vec.z);
    }

    public boolean containsInclusive(final double x, final double y, final double z) {
        return x >= this.minX && x <= this.maxX && y >= this.minY && y <= this.maxY && z >= this.minZ && z <= this.maxZ;
    }

    public static PositionSearchAABB containingSphereNormal(final Vec3 center, final double radius) {
        return PositionSearchAABB.containingSphere(center, radius, WITHIN_SQUARED);
    }

    public static PositionSearchAABB containingSphereExplosion(final Vec3 center, final double radius) {
        return PositionSearchAABB.containingSphere(center, radius, WITHIN_EXPLOSION);
    }

    public static PositionSearchAABB containingSphere(final Vec3 center, final double radius, DoubleBiPredicate distance) {
        final double minX = PositionSearchAABB.adjustMin(center.x, radius, distance);
        final double minY = PositionSearchAABB.adjustMin(center.y, radius, distance);
        final double minZ = PositionSearchAABB.adjustMin(center.z, radius, distance);
        final double maxX = PositionSearchAABB.adjustMax(center.x, radius, distance);
        final double maxY = PositionSearchAABB.adjustMax(center.y, radius, distance);
        final double maxZ = PositionSearchAABB.adjustMax(center.z, radius, distance);

        return new PositionSearchAABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @FunctionalInterface
    public interface DoubleBiPredicate {
        boolean test(double dx, double radius);
    }

    private static final DoubleBiPredicate WITHIN_SQUARED = (delta, radius) -> {
        return !(delta * delta > radius * radius);
    };

    private static final DoubleBiPredicate WITHIN_EXPLOSION = (delta, radius) -> {
        return !(Math.sqrt(delta * delta) / radius > 1);
    };

    public static double adjustMinNormal(final double center, final double radius) {
        return adjustMin(center, radius, WITHIN_SQUARED);
    }

    public static double adjustMaxNormal(final double center, final double radius) {
        return adjustMax(center, radius, WITHIN_SQUARED);
    }

    // TODO: Someone really good with floating point math should check these
    // Note: Supposedly these breakdown at radius <1E-100
    /**
     * Returns a conservative lower bound {@code x <= center} guaranteed to enclose all
     * finite {@code double} values satisfying {@code withinRadius.test(x - center, radius)}.
     *
     * <p>When no catastrophic cancellation occurs, returns the exact tightest IEEE-754 bound.
     * Under catastrophic cancellation, steps outward by {@code 2 * ulp(center)} (≤ 2 ULPs
     * of the world coordinate) in O(1) with zero loops.
     */
    public static double adjustMin(
            final double center,
            final double radius,
            final DoubleBiPredicate withinRadius
    ) {
        if (radius <= 0.0) {
            return center;
        }

        final double estimate = center - radius;
        final double ulpCenter = Math.ulp(center);

        // Catastrophic cancellation path (center > 0 and 0.5*center <= radius < 2*center):
        // estimate is exact by Sterbenz's Lemma, and the true threshold is within
        // +-1.5 * ulp(center) of estimate. Stepping outward by 2 * ulp(center) guarantees
        // zero false negatives in O(1) with zero predicate calls.
        if (Math.ulp(estimate) < ulpCenter) {
            return Math.min(center, estimate - 2.0 * ulpCenter);
        }

        // Exact fast path: no catastrophic cancellation (ulp(estimate) >= ulp(center)).
        // The exact IEEE-754 threshold is guaranteed to be within +-2 ULPs of estimate.
        if (withinRadius.test(estimate - center, radius)) {
            final double oneOut = Math.nextDown(estimate);
            if (withinRadius.test(oneOut - center, radius)) {
                final double twoOut = Math.nextDown(oneOut);
                return withinRadius.test(twoOut - center, radius) ? twoOut : oneOut;
            }
            return estimate;
        } else {
            final double oneIn = Math.nextUp(estimate);
            if (withinRadius.test(oneIn - center, radius)) {
                return oneIn;
            }
            final double twoIn = Math.nextUp(oneIn);
            return withinRadius.test(twoIn - center, radius) ? twoIn : center;
        }
    }

    /**
     * Returns a conservative upper bound {@code x >= center} guaranteed to enclose all
     * finite {@code double} values satisfying {@code withinRadius.test(x - center, radius)}.
     *
     * <p>When no catastrophic cancellation occurs, returns the exact tightest IEEE-754 bound.
     * Under catastrophic cancellation, steps outward by {@code 2 * ulp(center)} (≤ 2 ULPs
     * of the world coordinate) in O(1) with zero loops.
     */
    public static double adjustMax(
            final double center,
            final double radius,
            final DoubleBiPredicate withinRadius
    ) {
        if (radius <= 0.0) {
            return center;
        }

        final double estimate = center + radius;
        final double ulpCenter = Math.ulp(center);

        // Catastrophic cancellation path (center < 0 and 0.5*|center| <= radius < 2*|center|):
        // estimate is exact by Sterbenz's Lemma, and the true threshold is within
        // +-1.5 * ulp(center) of estimate. Stepping outward by 2 * ulp(center) guarantees
        // zero false negatives in O(1) with zero predicate calls.
        if (Math.ulp(estimate) < ulpCenter) {
            return Math.max(center, estimate + 2.0 * ulpCenter);
        }

        // Exact fast path: no catastrophic cancellation (ulp(estimate) >= ulp(center)).
        // The exact IEEE-754 threshold is guaranteed to be within +-2 ULPs of estimate.
        if (withinRadius.test(estimate - center, radius)) {
            final double oneOut = Math.nextUp(estimate);
            if (withinRadius.test(oneOut - center, radius)) {
                final double twoOut = Math.nextUp(oneOut);
                return withinRadius.test(twoOut - center, radius) ? twoOut : oneOut;
            }
            return estimate;
        } else {
            final double oneIn = Math.nextDown(estimate);
            if (withinRadius.test(oneIn - center, radius)) {
                return oneIn;
            }
            final double twoIn = Math.nextDown(oneIn);
            return withinRadius.test(twoIn - center, radius) ? twoIn : center;
        }
    }
}
