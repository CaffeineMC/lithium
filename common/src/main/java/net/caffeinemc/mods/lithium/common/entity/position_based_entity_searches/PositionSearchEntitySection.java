package net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches;

import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.Continuation;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

/**
 * Contract: callers must ensure {@code T} is {@link net.minecraft.world.entity.Entity} (or a subclass)
 * and that {@link EntityTypeTest#tryCast} returns an {@code Entity};
 */
public interface PositionSearchEntitySection<T extends EntityAccess> {
    Continuation lithium$getEntitiesByPosition(final PositionSearchAABB bb, final AbortableIterationConsumer<T> entities);
    <U extends T> Continuation lithium$getEntitiesByPosition(final EntityTypeTest<T, U> type, final PositionSearchAABB bb, final AbortableIterationConsumer<? super U> consumer);
}
