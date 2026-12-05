package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping;

import net.caffeinemc.mods.lithium.common.block.entity.LastTickTimeTracker;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LevelChunk.RebindableTickingBlockEntityWrapper.class)
public class RebindableTickingBlockEntityWrapperMixin implements LastTickTimeTracker {

    @Unique
    //Used for hoppers, but circumventing issues caused by block entity sleeping.
    // Hoppers do not initialize their tickedGameTime field, so uninitialized or 0 is the correct value here.
    private long lastTickTime;

    @Override
    public void lithium$setLastTickTime(long tickingOrder) {
        this.lastTickTime = tickingOrder;
    }

    @Override
    public long lithium$getLastTickTime() {
        return this.lastTickTime;
    }
}
