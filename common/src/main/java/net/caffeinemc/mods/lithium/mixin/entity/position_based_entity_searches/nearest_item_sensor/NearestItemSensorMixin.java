package net.caffeinemc.mods.lithium.mixin.entity.position_based_entity_searches.nearest_item_sensor;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchAABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.sensing.NearestItemSensor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;

import java.util.function.Predicate;

@Mixin(NearestItemSensor.class)
public class NearestItemSensorMixin {
    @Unique
    private double normalMinY;

    @Final
    @Shadow
    public static int MAX_DISTANCE_TO_WANTED_ITEM;

    @WrapOperation(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(DDD)Lnet/minecraft/world/phys/AABB;"))
    private AABB usePositionSearch(AABB instance, double xAdd, double yAdd, double zAdd,
                                   Operation<AABB> original, @Local(name = "body", argsOnly = true) Mob body) {
        final Vec3 pos = body.position();
        final double distanceLimit = MAX_DISTANCE_TO_WANTED_ITEM;
        if (xAdd < distanceLimit || zAdd < distanceLimit || pos.y != instance.minY || distanceLimit < 1E-10F) {
            // Assumptions violated:
            // Expect x,z inflation to match or exceed MAX_DISTANCE_TO_WANTED_ITEM
            // Expect mob Y to equal AABB min Y
            // Technically x,z can be shifted, but as long as mob position is within the AABB (everything vanilla does)
            // it should be fine.
            // NOTE: This also requires items to not have offset bounding boxes
            this.normalMinY = Double.NEGATIVE_INFINITY;
            return original.call(instance, xAdd, yAdd, zAdd);
        }

        // [Vanilla Copy] Everything that normally makes it past the distance check must be returned by getEntities
        // Note: This is more complicated because normally the distance sphere is not fully contained by Y
        final double xMin = PositionSearchAABB.adjustMinNormal(pos.x, distanceLimit);
        this.normalMinY = pos.y - yAdd;

        final double yMinDistance = PositionSearchAABB.adjustMinNormal(pos.y, distanceLimit);
        final double yMinCapped = this.normalMinY - 4; // Account for this not using intersection check and for resized items
        final double yMin = Math.max(yMinDistance, yMinCapped);

        final double zMin = PositionSearchAABB.adjustMinNormal(pos.z, distanceLimit);
        final double xMax = PositionSearchAABB.adjustMaxNormal(pos.x, distanceLimit);

        final double yMaxDistance = PositionSearchAABB.adjustMaxNormal(pos.y, distanceLimit);
        final double yMaxCapped = Math.nextDown(instance.maxY + yAdd); // Vanilla is not inclusive, this Lithium search is
        final double yMax = Math.min(yMaxDistance, yMaxCapped);
        final double zMax = PositionSearchAABB.adjustMaxNormal(pos.z, distanceLimit);

        return new PositionSearchAABB(xMin, yMin, zMin, xMax, yMax, zMax);
    }

    @Unique
    private final Predicate<Entity> yMinIntersectionPredicate = entity -> entity.getBoundingBox().maxY > this.normalMinY;

    @ModifyArg(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)V",
        at = @At(value = "INVOKE",
                target = "Lnet/minecraft/server/level/ServerLevel;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"
        ), index = 2
    )
    private Predicate<Entity> addBackYIntersectionCheck(Predicate<Entity> predicate) {
        if (this.normalMinY == Double.NEGATIVE_INFINITY) {
            return predicate;
        }
        // If predicate is still modified here, turn off the mixin
        // TODO: Clean way to detect that the predicate is different
        // TODO: This doesn't feel right - replace with something cleaner that also doesn't allocate
        return this.yMinIntersectionPredicate;
    }
}
