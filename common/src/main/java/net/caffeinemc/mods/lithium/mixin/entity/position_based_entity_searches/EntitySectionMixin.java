package net.caffeinemc.mods.lithium.mixin.entity.position_based_entity_searches;

import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchAABB;
import net.caffeinemc.mods.lithium.common.entity.position_based_entity_searches.PositionSearchEntitySection;
import net.caffeinemc.mods.lithium.mixin.alloc.entity_iteration.ClassInstanceMultiMapAccessor;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.util.ClassInstanceMultiMap;
import net.minecraft.util.Continuation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntityTypeTest;
import org.spongepowered.asm.mixin.*;

import java.util.Collection;

@Mixin(EntitySection.class)
public class EntitySectionMixin<T extends EntityAccess> implements PositionSearchEntitySection<T> {
    @Final
    @Shadow
    private ClassInstanceMultiMap<T> storage;

    @Override
    public Continuation lithium$getEntitiesByPosition(PositionSearchAABB bb, AbortableIterationConsumer<T> entities) {
        // ClassInstanceMultiMapAccessor cast is guaranteed because this mixin depends on mixin.alloc.entity_iteration
        for (T entity : ((ClassInstanceMultiMapAccessor<T>) this.storage).getAllInstances()) {
            if (bb.containsInclusive(((Entity) entity).position())
                    && entities.accept(entity).shouldAbort()) {
                return Continuation.ABORT;
            }
        }

        return Continuation.CONTINUE;
    }

    @Override
    public <U extends T> Continuation lithium$getEntitiesByPosition(EntityTypeTest<T, U> type, PositionSearchAABB bb, AbortableIterationConsumer<? super U> consumer) {
        Collection<? extends T> foundEntities = this.storage.find(type.getBaseClass());
        if (foundEntities.isEmpty()) {
            return Continuation.CONTINUE;
        }

        for(T entity : foundEntities) {
            U maybeEntity = type.tryCast(entity);
            if (maybeEntity != null) {
                if (bb.containsInclusive(((Entity) maybeEntity).position())
                        && consumer.accept(maybeEntity).shouldAbort()) {
                    return Continuation.ABORT;
                }
            }
        }

        return Continuation.CONTINUE;
    }
}
