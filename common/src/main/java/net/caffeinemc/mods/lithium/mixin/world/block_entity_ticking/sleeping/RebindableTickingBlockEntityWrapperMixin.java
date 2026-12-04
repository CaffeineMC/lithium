package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping;

import net.caffeinemc.mods.lithium.common.block.entity.BlockEntityTickingOrder;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LevelChunk.RebindableTickingBlockEntityWrapper.class)
public class RebindableTickingBlockEntityWrapperMixin implements BlockEntityTickingOrder {

    @Unique
    private long tickingOrder;

    @Override
    public void lithium$setTickingOrder(long tickingOrder) {
        this.tickingOrder = tickingOrder;
    }

    @Override
    public long lithium$getTickingOrder() {
        return this.tickingOrder;
    }
}
