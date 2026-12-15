package net.caffeinemc.mods.lithium.mixin.entity.position_based_entity_searches;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchAABB;
import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchEntitySection;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(EntitySectionStorage.class)
public abstract class EntitySectionStorageMixin<T extends EntityAccess> {
    @Shadow
    public abstract void forEachAccessibleNonEmptySection(AABB bb, AbortableIterationConsumer<EntitySection<T>> output);

    @Shadow
    @Final
    private Class<T> entityClass;

    @ModifyConstant(method = "forEachAccessibleNonEmptySection",
    slice = @Slice(
            from = @At(value = "FIELD", target = "Lnet/minecraft/world/phys/AABB;minX:D", opcode = Opcodes.GETFIELD),
            to = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;asLong(III)J", ordinal = 0)
    ),
    constant = @Constant(doubleValue = 2.0))
    private double modifyXZExpansion(double constant, @Local(name = "bb", argsOnly = true) AABB bb) {
        return bb instanceof PositionSearchAABB ? 0.0: constant;
    }

    @ModifyConstant(method = "forEachAccessibleNonEmptySection",
    slice = @Slice(
            from = @At(value = "FIELD", target = "Lnet/minecraft/world/phys/AABB;minY:D", opcode = Opcodes.GETFIELD),
            to = @At(value = "FIELD", target = "Lnet/minecraft/world/phys/AABB;maxY:D", opcode = Opcodes.GETFIELD)
    ),
    constant = @Constant(doubleValue = 4.0))
    private double modifyYExpansion(double constant, @Local(name = "bb", argsOnly = true) AABB bb) {
        return bb instanceof PositionSearchAABB ? 0.0 : constant;
    }

    @WrapMethod(method = "getEntities(Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)V")
    private void addGetEntitiesByPos(AABB bb, AbortableIterationConsumer<T> output, Operation<Void> original) {
        if (bb instanceof PositionSearchAABB searchBox && Entity.class.isAssignableFrom(entityClass)) {
            this.forEachAccessibleNonEmptySection(bb,
                    (section) ->
                            ((PositionSearchEntitySection<T>)section).lithium$getEntitiesByPosition(searchBox, output)
            );
            return;
        }

        original.call(bb, output);
    }

    @WrapMethod(method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/util/AbortableIterationConsumer;)V")
    private<U extends T> void addGetEntitiesByPos(EntityTypeTest<T, U> type, AABB bb, AbortableIterationConsumer<U> consumer, Operation<Void> original) {
        if (bb instanceof PositionSearchAABB searchBox && Entity.class.isAssignableFrom(entityClass)) {
            this.forEachAccessibleNonEmptySection(bb,
                    (section) ->
                            ((PositionSearchEntitySection<T>)section).lithium$getEntitiesByPosition(type, searchBox, consumer)
            );
            return;
        }

        original.call(type, bb, consumer);
    }

}
