package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import net.caffeinemc.mods.lithium.common.block.entity.LastTickTimeTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelAccessor {

    @Inject(method = "tickBlockEntities", at = @At(value = "HEAD"))
    private void setTimeRef(CallbackInfo ci, @Share("gameTime") LocalLongRef gameTime) {
        gameTime.set(this.getGameTime());
    }
    @Inject(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/TickingBlockEntity;tick()V"))
    private void setTickerTime(CallbackInfo ci, @Local(name = "ticker") TickingBlockEntity ticker, @Share("gameTime") LocalLongRef gameTime) {
        if (ticker instanceof LevelChunk.RebindableTickingBlockEntityWrapper) {
            ((LastTickTimeTracker) ticker).lithium$setLastTickTime(gameTime.get());
        }
    }

    @WrapOperation(
            method = "tickBlockEntities",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;shouldTickBlocksAt(Lnet/minecraft/core/BlockPos;)Z"),
            require = 0
    )
    private boolean shouldTickBlockPosFilterNull(Level instance, BlockPos pos, Operation<Boolean> original) {
        if (pos == null) {
            return false;
        }
        return original.call(instance, pos);
    }
}
