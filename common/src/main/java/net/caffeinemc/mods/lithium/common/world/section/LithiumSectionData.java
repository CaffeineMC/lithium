package net.caffeinemc.mods.lithium.common.world.section;

import net.caffeinemc.mods.lithium.common.block.BlockListeningSection;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlagHolder;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlags;
import net.caffeinemc.mods.lithium.common.block.TrackedBlockStatePredicate;
import net.caffeinemc.mods.lithium.common.tracking.block.ChunkSectionChangeCallback;
import net.caffeinemc.mods.lithium.common.tracking.block.LithiumBlockCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;

import java.util.Arrays;

public interface LithiumSectionData {

    class SectionData {
        LevelChunkSection chunkSection;

        //Block counts for each block state predicate.
        private short[] countsByFlag;
        //Version for data invalidation in case block state predicates changed due to data pack reloads
        private int version;
        private boolean initialized;
        private boolean countsValid;

        private ChunkSectionChangeCallback changeListener;

        private byte[] randomTickableBlocksByY;

        public SectionData(LevelChunkSection chunkSection) {
            this.chunkSection = chunkSection;
            this.countsByFlag = null;
            this.version = BlockStateFlags.tracked_flags_version;
            this.initialized = false;
            this.countsValid = false;
            this.changeListener = null;
        }

        public void prepareInitCountsByFlag() {
            this.initialized = false;
            this.countsValid = false;
            this.countsByFlag = new short[BlockStateFlags.NUM_TRACKED_FLAGS];
            this.version = BlockStateFlags.tracked_flags_version;
        }

        public void beforeBlockCounterCounting(LithiumBlockCounter lithiumBlockCounter) {
            this.prepareInitCountsByFlag();
            lithiumBlockCounter.lithium$initBlockCounter(this.countsByFlag);
        }

        public void afterBlockCounterCounted(LithiumBlockCounter lithiumBlockCounter) {
            lithiumBlockCounter.lithium$invalidateBlockCounter();
            this.initialized = true;
            this.countsValid = true;
        }

        public void resetCountsByFlag() {
            this.initialized = false;
            this.countsValid = false;
            this.countsByFlag = null;
            this.version = BlockStateFlags.tracked_flags_version;
        }

        private void ensureUpdated(boolean requireCounts) {
            if (this.version != BlockStateFlags.tracked_flags_version) {
                this.resetCountsByFlag();
            }
            if (!this.initialized || requireCounts && !this.countsValid) {
                this.resetCountsByFlag();
                if (requireCounts) {
                    this.chunkSection.recalcBlockCounts();
                } else {
                    this.initCountsFromPalette();
                }
                if (!this.initialized || this.version != BlockStateFlags.tracked_flags_version) {
                    throw new IllegalStateException("Failed to initialize countsByFlag for chunk section " + this.chunkSection);
                }
            }
        }

        public short getBlockCount(int predicateIndex) {
            this.ensureUpdated(true);
            return this.countsByFlag[predicateIndex];
        }

        public boolean maybeHasAnyBlock(int predicateIndex) {
            this.ensureUpdated(false);
            return this.countsByFlag[predicateIndex] != 0;
        }

        public void initCountsFromPalette() {
            this.prepareInitCountsByFlag();
            PalettedContainer<BlockState> states = this.chunkSection.getStates();
            for (TrackedBlockStatePredicate trackedBlockStatePredicate : BlockStateFlags.TRACKED_FLAGS) {
                if (states.maybeHas(trackedBlockStatePredicate)) {
                    this.countsByFlag[trackedBlockStatePredicate.getIndex()] = 16 * 16 * 16;
                }
            }
            this.initialized = true;
            this.countsValid = this.chunkSection.getStates().bitsPerEntry() <= 0; //In case the palette is only a single entry, counts are valid.
        }


        public void setChangeListener(ChunkSectionChangeCallback changeListener) {
            this.changeListener = changeListener;
        }

        public ChunkSectionChangeCallback getChangeListener() {
            return this.changeListener;
        }

        public byte[] getRandomTickableBlocksByY() {
            return this.randomTickableBlocksByY;
        }

        public void setRandomTickableBlocksByY(byte[] randomTickableBlocksByY) {
            if (randomTickableBlocksByY.length != RandomTickingSectionDataHelper.BYTE_COUNT) {
                throw new IllegalArgumentException("Invalid randomTickableBlocksByY length: " + randomTickableBlocksByY.length + ", expected " + RandomTickingSectionDataHelper.BYTE_COUNT);
            }
            this.randomTickableBlocksByY = randomTickableBlocksByY;
        }

        @Override
        public String toString() {
            return "SectionData[" +
                    "countsByFlag=" + Arrays.toString(this.countsByFlag) + ", " +
                    "version=" + this.version + ", " +
                    "initialized=" + this.initialized + ", " +
                    "countsValid=" + this.countsValid + ", " +
                    "changeListener=" + this.changeListener + ", " +
                    "randomTickableBlocksByY=" + Arrays.toString(this.randomTickableBlocksByY) + "]";
        }

        public void trackBlockStateChange(BlockState newState, BlockState oldState, int x, int y, int z) {
            this.updateBlockCounts((BlockStateFlagHolder) newState, (BlockStateFlagHolder) oldState);

            ChunkSectionChangeCallback changeListener = this.getChangeListener();
            if (changeListener != null) {
                changeListener.onBlockChange((BlockListeningSection) this.chunkSection, x, y, z, oldState, newState);
            }

        }

        private void updateBlockCounts(BlockStateFlagHolder newState, BlockStateFlagHolder oldState) {
            short[] countsByFlag = this.countsByFlag;
            if (countsByFlag != null) {
                int prevFlags = oldState.lithium$getAllFlags();
                int flags = newState.lithium$getAllFlags();

                int flagsXOR = prevFlags ^ flags;
                //iterate over indices that changed and update each counter
                int flagIndex;

                while ((flagIndex = Integer.numberOfTrailingZeros(flagsXOR)) < 32 && flagIndex < countsByFlag.length) {
                    int flagBit = 1 << flagIndex;
                    //either count up by one (prevFlag not set) or down by one (prevFlag set)
                    if ((flagsXOR & flagBit) != 0) {
                        countsByFlag[flagIndex] += (short) (1 - (((prevFlags >>> flagIndex) & 1) << 1));
                    }
                    flagsXOR &= ~flagBit;
                }
            }
        }
    }

    LithiumSectionData.SectionData lithium$getSectionData();

    LithiumSectionData.SectionData lithium$getSectionDataDirect();
}
