package net.caffeinemc.mods.lithium.mixin.entity.position_based_entity_searches.firework_rocket_explosions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchAABB;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin {
    @WrapOperation(method = "dealExplosionDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;inflate(D)Lnet/minecraft/world/phys/AABB;"))
    private AABB inflateBoundingBox(AABB instance, double amountToAddInAllDirections,
                                    Operation<AABB> original, @Local(name = "rocketPos") Vec3 rocketPos) {
        if (amountToAddInAllDirections < 1E-10F) {
            return original.call(instance, amountToAddInAllDirections);
        }

        // [Vanilla Copy] Everything that normally makes it past the distance check must be returned by getEntities
        return PositionSearchAABB.containingSphereNormal(rocketPos, amountToAddInAllDirections);
    }
}
