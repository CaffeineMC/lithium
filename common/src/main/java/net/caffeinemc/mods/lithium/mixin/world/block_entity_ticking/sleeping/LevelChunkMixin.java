package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping;

import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.block.entity.SleepingBlockEntity;
import net.caffeinemc.mods.lithium.common.block.entity.TickingBlockEntityWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class LevelChunkMixin {

    @Inject(
            method = "lambda$updateBlockEntityTicker$0",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addBlockEntityTicker(Lnet/minecraft/world/level/block/entity/TickingBlockEntity;)V")
    )
    private void setBlockEntityTickingOrder(BlockEntity blockEntity, BlockEntityTicker<?> ticker, BlockPos blockPos, LevelChunk.RebindableTickingBlockEntityWrapper existingTicker, CallbackInfoReturnable<?> cir, @Local(name = "result") LevelChunk.RebindableTickingBlockEntityWrapper newTicker) {
        if (blockEntity instanceof SleepingBlockEntity sleepingBlockEntity) {
            sleepingBlockEntity.lithium$setTickWrapper((TickingBlockEntityWrapper) newTicker);
        }
    }

    @Inject(
            method = "lambda$updateBlockEntityTicker$0",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunk$RebindableTickingBlockEntityWrapper;rebind(Lnet/minecraft/world/level/block/entity/TickingBlockEntity;)V")
    )
    private void setBlockEntityTickingOrder(BlockEntity blockEntity, BlockEntityTicker<?> ticker, BlockPos blockPos, LevelChunk.RebindableTickingBlockEntityWrapper existingTicker, CallbackInfoReturnable<?> cir) {
        if (blockEntity instanceof SleepingBlockEntity sleepingBlockEntity) {
            sleepingBlockEntity.lithium$setTickWrapper((TickingBlockEntityWrapper) existingTicker);
        }
    }

}
