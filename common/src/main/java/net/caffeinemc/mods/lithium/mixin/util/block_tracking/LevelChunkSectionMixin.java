package net.caffeinemc.mods.lithium.mixin.util.block_tracking;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.lithium.common.block.BlockCountingSection;
import net.caffeinemc.mods.lithium.common.block.BlockListeningSection;
import net.caffeinemc.mods.lithium.common.block.TrackedBlockStatePredicate;
import net.caffeinemc.mods.lithium.common.tracking.block.ChunkSectionChangeCallback;
import net.caffeinemc.mods.lithium.common.tracking.block.LithiumBlockCounter;
import net.caffeinemc.mods.lithium.common.tracking.block.SectionedBlockChangeTracker;
import net.caffeinemc.mods.lithium.common.world.section.LithiumSectionData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keep track of how many blocks that meet certain criteria are in this chunk section.
 * E.g. if no over-sized blocks are there, collision code can skip a few blocks.
 *
 * @author 2No2Name
 */
@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionMixin implements BlockCountingSection, BlockListeningSection, LithiumSectionData {

    @Inject(
            method = "<init>(Lnet/minecraft/world/level/chunk/PalettedContainerFactory;)V",
            at = @At("RETURN")
    )
    private void initAirSection(PalettedContainerFactory palettedContainerFactory, CallbackInfo ci) {
        SectionData sectionData = this.lithium$getSectionData();
        //Lazy init is possible, but may cause unexpected lag spikes
        //Instead of initializing all flag counters to 0, initialize them correctly in case they accept air. The entire section should always be air here.
        sectionData.initCountsFromPalette();
    }

    @WrapOperation(
            method = "recalcBlockCounts()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/PalettedContainer;count(Lnet/minecraft/world/level/chunk/PalettedContainer$CountConsumer;)V"
            )
    )
    private void initLithiumBlockCounter(PalettedContainer<BlockState> instance, PalettedContainer.CountConsumer<BlockState> output, Operation<Void> original) {

        if (output instanceof LithiumBlockCounter lithiumBlockCounter) {
            this.lithium$getSectionData().beforeBlockCounterCounting(lithiumBlockCounter);
        }

        original.call(instance, output);

        if (output instanceof LithiumBlockCounter lithiumBlockCounter) {
            this.lithium$getSectionData().afterBlockCounterCounted(lithiumBlockCounter);
        }
    }

    @Inject(
            method = "read(Lnet/minecraft/network/FriendlyByteBuf;)V",
            at = @At(value = "HEAD")
    )
    private void resetData(FriendlyByteBuf buf, CallbackInfo ci) {
        SectionData sectionData = this.lithium$getSectionData();
        sectionData.resetCountsByFlag();
    }

    @Inject(
            method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(value = "RETURN")
    )
    private void onSetBlockState(int sectionX, int sectionY, int sectionZ, BlockState state, boolean checkThreading, CallbackInfoReturnable<BlockState> cir, @Local(name = "previous") BlockState oldState) {
        this.lithium$getSectionData().trackBlockStateChange(state, oldState, sectionX, sectionY, sectionZ);
    }

    @Override
    public short lithium$getCount(int predicateIndex) {
        SectionData sectionData = this.lithium$getSectionData();
        return sectionData.getBlockCount(predicateIndex);
    }

    @Override
    public boolean lithium$mayContainAny(TrackedBlockStatePredicate trackedBlockStatePredicate) {
        SectionData sectionData = this.lithium$getSectionData();
        return sectionData.maybeHasAnyBlock(trackedBlockStatePredicate.getIndex());
    }

    @Override
    public void lithium$addToCallback(SectionedBlockChangeTracker tracker, long sectionPos, Level world) {
        SectionData sectionData = this.lithium$getSectionData();
        if (sectionData.getChangeListener() == null) {
            if (sectionPos == Long.MIN_VALUE || world == null) {
                throw new IllegalArgumentException("Expected world and section pos during intialization!");
            }
            sectionData.setChangeListener(ChunkSectionChangeCallback.create(sectionPos, world));
        }

        sectionData.getChangeListener().addTracker(tracker);
    }

    @Override
    public void lithium$removeFromCallback(SectionedBlockChangeTracker tracker) {
        ChunkSectionChangeCallback changeListener = this.lithium$getSectionData().getChangeListener();
        if (changeListener != null) {
            changeListener.removeTracker(tracker);
        }
    }
}
