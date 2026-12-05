package net.caffeinemc.mods.lithium.mixin.world.block_entity_ticking.sleeping.crafter;

import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.block.entity.SetChangedHandlingBlockEntity;
import net.caffeinemc.mods.lithium.common.block.entity.SleepingBlockEntity;
import net.caffeinemc.mods.lithium.common.block.entity.TickingBlockEntityWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrafterBlockEntity.class)
public class CrafterBlockEntityMixin extends BlockEntity implements SleepingBlockEntity, SetChangedHandlingBlockEntity {

    @Shadow
    private int craftingTicksRemaining;
    @Unique
    private TickingBlockEntityWrapper tickWrapper = null;

    public CrafterBlockEntityMixin(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    @Override
    public TickingBlockEntityWrapper lithium$getTickWrapper() {
        return this.tickWrapper;
    }

    @Override
    public void lithium$setTickWrapper(TickingBlockEntityWrapper tickWrapper) {
        this.tickWrapper = tickWrapper;
    }


    @Inject(method = "serverTick", at = @At("RETURN"))
    private static void checkSleep(CallbackInfo ci, @Local(argsOnly = true) CrafterBlockEntity crafterBlockEntity, @Local int remainingTicks) {
        if (remainingTicks < 0) {
            ((CrafterBlockEntityMixin) (Object) crafterBlockEntity).checkSleep();
        }
    }

    @Unique
    private void checkSleep() {
        if (this.craftingTicksRemaining == 0) {
            this.lithium$startSleeping();
        }
    }

    @Inject(
            method = {
                    "loadAdditional",
                    "setCraftingTicksRemaining"
            },
            at = @At("RETURN")
    )
    private void wakeUpAfterRemainingTicksChanged(CallbackInfo ci) {
        if (this.level != null && !this.level.isClientSide()) {
            this.lithium$stopSleeping();
        }
    }

    @Override
    public void lithium$handleSetChanged() {
        if (this.level != null && !this.level.isClientSide()) {
            this.lithium$stopSleeping();
        }
    }
}
