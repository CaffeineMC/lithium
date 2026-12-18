package net.caffeinemc.mods.lithium.mixin.minimal_nonvanilla.collisions.empty_space;

import net.caffeinemc.mods.lithium.common.entity.LithiumEntityCollisions;
import net.caffeinemc.mods.lithium.common.shapes.VoxelShapeHelper;
import net.caffeinemc.mods.lithium.common.util.collections.ScratchList;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
import java.util.Optional;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelAccessor {


    @Override
    public Optional<Vec3> findFreePosition(@Nullable Entity collidingEntity, VoxelShape collidingShape, Vec3 originalPosition, double maxXOffset, double maxYOffset, double maxZOffset) {
        if (collidingShape.isEmpty()) {
            return Optional.empty();
        } else {
            AABB collidingBox = collidingShape.bounds();
            AABB searchBox = collidingBox.inflate(maxXOffset, maxYOffset, maxZOffset);

            List<VoxelShape> blockCollisions = LithiumEntityCollisions.getBlockCollisions((Level) (Object) this, collidingEntity, searchBox);
            if (blockCollisions.isEmpty()) {
                return collidingShape.closestPointTo(originalPosition);
            }
            WorldBorder worldBorder = this.getWorldBorder();
            if (worldBorder != null) {
                double sideLength = Math.max(searchBox.getXsize(), searchBox.getZsize());
                double centerX = Mth.lerp(0.5, searchBox.minX, searchBox.maxX);
                double centerZ = Mth.lerp(0.5, searchBox.minZ, searchBox.maxZ);

                //Use a magic margin of 2 blocks to avoid any over-sized blocks being handled incorrectly
                boolean worldBorderIsNearby = 2 + 2 * sideLength >= worldBorder.getDistanceToBorder(centerX, centerZ);
                if (worldBorderIsNearby) {
                    blockCollisions.removeIf(voxelShape -> !worldBorder.isWithinBounds(voxelShape.bounds()));
                }
            }

            try (var boxes = ScratchList.<AABB>acquire()) {
                for (VoxelShape blockCollision : blockCollisions) {
                    for (AABB box : blockCollision.toAabbs()) {
                        // Like vanilla, fold the boxes with the entity / the max offset.
                        boxes.list.add(box.inflate(maxXOffset / 2.0, maxYOffset / 2.0, maxZOffset / 2.0));
                    }
                }
                return VoxelShapeHelper.getClosestPointTo(originalPosition, collidingShape, boxes.list);
            }
        }
    }
}
