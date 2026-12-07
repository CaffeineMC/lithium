package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping.hopper;

import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.block.entity.SleepingBlockEntity;
import net.caffeinemc.mods.lithium.common.block.entity.TickingBlockEntityWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

@Mixin(HopperBlockEntity.class)
public class HopperBlockEntityMixin extends BlockEntity implements SleepingBlockEntity {

    @Shadow
    private long tickedGameTime;

    @Shadow
    private native boolean isOnCooldown();

    @Unique
    private TickingBlockEntityWrapper tickWrapper = null;

    @SuppressWarnings("DataFlowIssue")
    @Inject(
            method = "tryMoveItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/HopperBlockEntity;Ljava/util/function/BooleanSupplier;)Z",
            at = @At(value = "RETURN", ordinal = 2)
    )
    private static void sleepIfNoCooldownAndLocked(Level world, BlockPos pos, BlockState state, HopperBlockEntity blockEntity, BooleanSupplier booleanSupplier, CallbackInfoReturnable<Boolean> cir) {
        if (!((HopperBlockEntityMixin) (Object) blockEntity).isOnCooldown() &&
                !((HopperBlockEntityMixin) (Object) blockEntity).lithium$isSleeping() &&
                !state.getValue(HopperBlock.ENABLED)) {
            ((HopperBlockEntityMixin) (Object) blockEntity).lithium$startSleeping();
        }
    }

    @Override
    public TickingBlockEntityWrapper lithium$getTickWrapper() {
        return this.tickWrapper;
    }

    @Override
    public void lithium$setTickWrapper(TickingBlockEntityWrapper tickWrapper) {
        this.tickWrapper = tickWrapper;
    }

    public HopperBlockEntityMixin(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }


    @Inject(
            method = "setCooldown(I)V",
            at = @At("HEAD")
    )
    private void wakeUpOnCooldownSet(int time, CallbackInfo ci) {
        this.lithium$stopSleeping();
    }

    @Inject(
            method = "ejectItems",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Direction;getOpposite()Lnet/minecraft/core/Direction;")
    )
    private static void updateTickedGameTimeOfReceivingSleepingHopper(CallbackInfoReturnable<Boolean> cir, @Local(name = "container") Container destination) {
        if (destination instanceof HopperBlockEntity && destination instanceof SleepingBlockEntity sleepingBlockEntity) {
            TickingBlockEntityWrapper lastTickTimeProvider = (TickingBlockEntityWrapper) sleepingBlockEntity.lithium$getTickWrapper();
            ((HopperBlockEntityMixin) destination).tickedGameTime = lastTickTimeProvider.lithium$getLastTickTime();
        }
    }
}
