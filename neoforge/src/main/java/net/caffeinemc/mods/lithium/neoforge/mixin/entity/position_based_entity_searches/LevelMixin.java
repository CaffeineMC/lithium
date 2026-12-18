package net.caffeinemc.mods.lithium.neoforge.mixin.entity.position_based_entity_searches;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchAABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Level.class)
public class LevelMixin {
    @WrapOperation(
            method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;intersects(Lnet/minecraft/world/phys/AABB;)Z")
    )
    private boolean useContainsForDragonParts(AABB bb, AABB aabb, Operation<Boolean> original,
                                              @Local(name = "dragonPart") PartEntity<?> partEntity) {
        if (bb instanceof PositionSearchAABB searchBox) {
            return searchBox.containsInclusive(partEntity.getX(), partEntity.getY(), partEntity.getZ());
        }
        return original.call(bb, aabb);
    }
}
