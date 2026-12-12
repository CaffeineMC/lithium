package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping;

import net.caffeinemc.mods.lithium.common.block.entity.TickingBlockEntityWrapper;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.RebindableTickingBlockEntityWrapper.class)
public class RebindableTickingBlockEntityWrapperMixin implements TickingBlockEntityWrapper {

    @Unique
    //Used for hoppers, but circumventing issues caused by block entity sleeping.
    // Hoppers do not initialize their tickedGameTime field, so uninitialized or 0 is the correct value here.
    private long lastTickTime;
    @Unique
    private boolean isSleeping;

    @Override
    public void lithium$setLastTickTime(long tickingOrder) {
        this.lastTickTime = tickingOrder;
    }

    @Override
    public long lithium$getLastTickTime() {
        return this.lastTickTime;
    }

    @Override
    public void lithium$startSleeping() {
        this.isSleeping = true;
    }

    @Override
    public boolean lithium$isSleeping() {
        return this.isSleeping;
    }

    @Override
    public void lithium$stopSleeping() {
        this.isSleeping = false;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void cancelWhenSleeping(CallbackInfo ci) {
        if (this.isSleeping) {
            ci.cancel();
        }
    }

    @Inject(
            method = "rebind", at = @At("HEAD")
    )
    private void wakeUp(TickingBlockEntity ticker, CallbackInfo ci) {
        if (this.lithium$isSleeping()) {
            this.lithium$stopSleeping();
        }
    }
}
