package net.caffeinemc.mods.lithium.mixin.entity.position_based_entity_searches.explosions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchAABB;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerExplosion.class)
public class ServerExplosionMixin {
    @Final
    @Shadow
    private Vec3 center;

    @WrapOperation(method = "hurtEntities", at = @At(value = "NEW", target = "net/minecraft/world/phys/AABB"))
    private AABB init(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, Operation<AABB> original, @Local(name = "doubleRadius") float doubleRadius) {
        if (doubleRadius < 1.0E-10F) {
            return original.call(minX, minY, minZ, maxX, maxY, maxZ);
        }
        // [Vanilla Copy] Everything that normally makes it past the distance check must be returned by getEntities
        // Note: Neoforge [for some reason] runs EventHooks.onExplosionDetonate on all entities within the search box
        // even though they might not be in range. So this can produce different results if mods use those hooks.
        return PositionSearchAABB.containingSphereExplosion(this.center, doubleRadius);
    }
}
