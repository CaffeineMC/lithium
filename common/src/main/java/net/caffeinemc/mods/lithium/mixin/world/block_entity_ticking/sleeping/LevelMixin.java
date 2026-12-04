package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.lithium.common.block.entity.BlockEntityTickingOrder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(Level.class)
public class LevelMixin {

    @Unique
    private long lithium$nextBlockEntityTickingOrder;

    @Inject(method = "addBlockEntityTicker", at = @At("HEAD"))
    private void setBlockEntityTickingOrder(TickingBlockEntity ticker, CallbackInfo ci) {
        if (ticker instanceof LevelChunk.RebindableTickingBlockEntityWrapper) {
            ((BlockEntityTickingOrder) ticker).lithium$setTickingOrder(++this.lithium$nextBlockEntityTickingOrder);
        }
    }

    @ModifyArg(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Ljava/util/List;addAll(Ljava/util/Collection;)Z"))
    private Collection<TickingBlockEntity> setBlockEntityTickingOrder(@NotNull Collection<TickingBlockEntity> c) {
        for (TickingBlockEntity ticker : c) {
            if (ticker instanceof LevelChunk.RebindableTickingBlockEntityWrapper) {
                ((BlockEntityTickingOrder) ticker).lithium$setTickingOrder(++this.lithium$nextBlockEntityTickingOrder);
            }
        }
        return c;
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
